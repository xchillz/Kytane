package com.github.khronosdevs.raknet.session.service;

import com.github.khronosdevs.logger.ThreadedLogger;
import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.binary.Binary;
import com.github.khronosdevs.raknet.protocol.EncapsulatedPacket;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.impl.UnconnectedPingPacket;
import com.github.khronosdevs.raknet.protocol.impl.UnconnectedPongPacket;
import com.github.khronosdevs.raknet.server.RakNetServer;
import com.github.khronosdevs.raknet.server.UDPServerSocket;
import com.github.khronosdevs.raknet.session.Session;
import io.netty.buffer.ByteBuf;
import io.netty.channel.socket.DatagramPacket;
import lombok.NonNull;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.locks.LockSupport;

public final class SessionServiceCoordinator {

    private final SessionService sessionService;
    private final PacketService packetService;
    private final StreamService streamService;
    private final SecurityService securityService;
    private final UDPServerSocket socket;
    private final ThreadedLogger logger;
    private final NetworkStatsService networkStatsService;
    private final RakNetServer rakNetServer;
    private final long serverId;
    private volatile boolean shutdown;

    private long ticks = 0;

    public SessionServiceCoordinator(@NonNull RakNetServer rakNetServer, UDPServerSocket socket) {
        this.serverId = new Random().nextLong();
        this.logger = rakNetServer.getLogger();
        this.socket = socket;
        this.rakNetServer = rakNetServer;
        this.streamService = new StreamService(rakNetServer);
        this.networkStatsService = new NetworkStatsService();
        this.packetService = new PacketService(this.networkStatsService, socket);
        this.securityService = new SecurityService(logger);
        this.sessionService = new SessionService(streamService, this.packetService, this.logger, rakNetServer.getPort(), this.serverId);
        this.shutdown = false;
    }

    public void start() throws Exception {
        final long TICK_INTERVAL_NS = 10_000_000L; // 10ms = 100 TPS
        long lastMeasure = System.nanoTime();
        int ticksProcessed = 0;

        while (!this.shutdown) {
            long start = System.nanoTime();
            int processed = 0;

            while (processed < 1000 && this.receivePackets()) {
                processed++;
            }

            //noinspection StatementWithEmptyBody
            while (this.receiveStream());

            this.tick();
            ticksProcessed++;

            long elapsed = System.nanoTime() - start;
            long sleepTime = TICK_INTERVAL_NS - elapsed;
            if (sleepTime > 0) {
                LockSupport.parkNanos(sleepTime);
            }

            if (System.nanoTime() - lastMeasure >= 1_000_000_000L) {
                double tps = ticksProcessed / ((System.nanoTime() - lastMeasure) / 1_000_000_000.0);
                this.logger.debug(String.format("Current TPS: %.2f", tps));
                lastMeasure = System.nanoTime();
                ticksProcessed = 0;
            }
        }
    }


    private boolean receivePackets() throws Exception {
        DatagramPacket datagram = this.socket.readPacket();
        if (datagram == null) {
            return false;
        }

        String source = datagram.sender().getHostString();
        if (this.securityService.isBlocked(source)) {
            return true;
        }

        this.securityService.registerPacket(source);

        ByteBuf byteBuf = datagram.content();
        if (byteBuf.readableBytes() == 0) {
            // Exit early to process another packet
            return true;
        }
        byte[] buffer = new byte[byteBuf.readableBytes()];
        byteBuf.readBytes(buffer);
        int len = buffer.length;
        int port = datagram.sender().getPort();

        this.networkStatsService.recordReceived(len);

        byte pid = buffer[0];

        if (pid == UnconnectedPongPacket.ID) {
            datagram.release();
            return false;
        }

        Optional<Packet> optionalPacket = this.packetService.create(pid);
        if (optionalPacket.isPresent()) {
            optionalPacket.get().buffer = buffer;
            this.sessionService.getSession(source, port).handlePacket(optionalPacket.get());
            datagram.release();
            return true;
        }

        if (pid == UnconnectedPingPacket.ID) {
            UnconnectedPingPacket packet = new UnconnectedPingPacket();
            packet.buffer = buffer;
            packet.decode();

            UnconnectedPongPacket pk = new UnconnectedPongPacket();
            pk.serverID = this.serverId;
            pk.pingID = packet.pingID;
            pk.serverName = "";
            this.packetService.sendPacket(pk, source, port);
            datagram.release();
            return false;
        } else {
            byte[] signature = {(byte)0xFE, (byte)0xFD};

            if (buffer.length < 2 || buffer[0] != signature[0] || buffer[1] != signature[1]) {
                this.securityService.block(source, 60);
                return true;
            }

            this.streamService.streamRAW(source, port, buffer);
            datagram.release();
            return true;
        }
    }

    private boolean receiveStream() throws Exception {
        byte[] packet = this.rakNetServer.readMainToThreadPacket();
        if (packet != null && packet.length > 0) {
            byte id = packet[0];
            int offset = 1;

            int len;
            String identifier;
            String address;
            int port;
            byte[] payload;
            int timeout;
            byte flags;

            switch (id) {
                case RakNet.PACKET_ENCAPSULATED:
                    len = packet[offset++];
                    identifier = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
                    offset += len;
                    if (this.sessionService.existsSession(identifier)) {
                        flags = packet[offset++];
                        byte[] buffer = Binary.subBytes(packet, offset);
                        this.sessionService.getSession(identifier)
                                .addEncapsulatedToQueue(EncapsulatedPacket.fromBinary(buffer, true), flags);
                    } else {
                        this.streamService.streamInvalid(identifier);
                    }
                    break;

                case RakNet.PACKET_RAW:
                    len = packet[offset++];
                    address = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
                    offset += len;
                    port = Binary.readShort(Binary.subBytes(packet, offset, 2));
                    offset += 2;
                    payload = Binary.subBytes(packet, offset);
                    this.socket.writePacket(payload, address, port);
                    break;

                case RakNet.PACKET_CLOSE_SESSION:
                case RakNet.PACKET_INVALID_SESSION:
                    len = packet[offset++];
                    identifier = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
                    if (this.sessionService.existsSession(identifier)) {
                        this.sessionService.removeSession(this.sessionService.getSession(identifier), "unknown");
                    } else if (id == RakNet.PACKET_CLOSE_SESSION) {
                        this.streamService.streamInvalid(identifier);
                    }
                    break;

                case RakNet.PACKET_SET_OPTION:
                    // TODO: Implement if needed
                    break;

                case RakNet.PACKET_BLOCK_ADDRESS:
                    len = packet[offset++];
                    address = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
                    offset += len;
                    timeout = Binary.readInt(Binary.subBytes(packet, offset, 4));
                    this.securityService.block(address, timeout);
                    break;

                case RakNet.PACKET_SHUTDOWN:
                    for (Session session : this.sessionService.getAllSessions()) {
                        this.sessionService.removeSession(session, "unknown");
                    }
                    this.socket.stop();
                    this.shutdown = true;
                    break;

                case RakNet.PACKET_EMERGENCY_SHUTDOWN:
                    this.shutdown = true;
                    break;

                default:
                    return false;
            }
            return true;
        }

        return false;
    }

    private void tick() throws Exception {
        if ((this.ticks & 0b1111) == 0) {
            this.streamService.streamOption("bandwidth", this.networkStatsService.getFormattedBandwidth());
        }

        sessionService.tick(System.currentTimeMillis());
        securityService.checkLimit();

        this.ticks += 1;
    }
}
