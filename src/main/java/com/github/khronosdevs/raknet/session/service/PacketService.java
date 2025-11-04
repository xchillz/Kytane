package com.github.khronosdevs.raknet.session.service;

import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import com.github.khronosdevs.raknet.protocol.impl.*;
import com.github.khronosdevs.raknet.server.UDPServerSocket;
import lombok.NonNull;

import java.util.Arrays;
import java.util.Optional;

public final class PacketService {

    private final PacketFactory[] pool = new PacketFactory[256];
    private final UDPServerSocket udpServerSocket;
    private final NetworkStatsService networkStatsService;

    public PacketService(NetworkStatsService networkStatsService, UDPServerSocket udpServerSocket) {
        Arrays.fill(this.pool, (PacketFactory) () -> null);
        this.networkStatsService = networkStatsService;
        this.udpServerSocket = udpServerSocket;

        this.register(UnconnectedPingPacketOpenConnectionsPacket.ID, new UnconnectedPingPacketOpenConnectionsPacket.Factory());
        this.register(OpenConnectionRequestOne.ID, new OpenConnectionRequestOne.Factory());
        this.register(OpenConnectionReplyOne.ID, new OpenConnectionReplyOne.Factory());
        this.register(OpenConnectionRequestTwo.ID, new OpenConnectionRequestTwo.Factory());
        this.register(OpenConnectionReplyTwo.ID, new OpenConnectionReplyTwo.Factory());
        this.register(UnconnectedPongPacket.ID, new UnconnectedPongPacket.Factory());
        this.register(AdvertiseSystemPacket.ID, new AdvertiseSystemPacket.Factory());
        this.register(DataPacketZero.ID, new DataPacketZero.Factory());
        this.register(DataPacketOne.ID, new DataPacketOne.Factory());
        this.register(DataPacketTwo.ID, new DataPacketTwo.Factory());
        this.register(DataPacketThree.ID, new DataPacketThree.Factory());
        this.register(DataPacketFour.ID, new DataPacketFour.Factory());
        this.register(DataPacketFive.ID, new DataPacketFive.Factory());
        this.register(DataPacketSix.ID, new DataPacketSix.Factory());
        this.register(DataPacketSeven.ID, new DataPacketSeven.Factory());
        this.register(DataPacketEight.ID, new DataPacketEight.Factory());
        this.register(DataPacketNine.ID, new DataPacketNine.Factory());
        this.register(DataPacketA.ID, new DataPacketA.Factory());
        this.register(DataPacketB.ID, new DataPacketB.Factory());
        this.register(DataPacketC.ID, new DataPacketC.Factory());
        this.register(DataPacketD.ID, new DataPacketD.Factory());
        this.register(DataPacketE.ID, new DataPacketE.Factory());
        this.register(DataPacketF.ID, new DataPacketF.Factory());
        this.register(NACKPacket.ID, new NACKPacket.Factory());
        this.register(ACKPacket.ID, new ACKPacket.Factory());
        this.register(PingDataPacket.ID, new PingDataPacket.Factory());
        this.register(PongDataPacket.ID, new PongDataPacket.Factory());
        this.register(ClientConnectDataPacket.ID, new ClientConnectDataPacket.Factory());
        this.register(ClientDisconnectDataPacket.ID, new ClientDisconnectDataPacket.Factory());
        this.register(ClientHandshakeDataPacket.ID, new ClientHandshakeDataPacket.Factory());
        this.register(ServerHandshakeDataPacket.ID, new ServerHandshakeDataPacket.Factory());
    }

    public void register(byte id, PacketFactory factory) {
        this.pool[id & 0xFF] = factory;
    }

    public Optional<Packet> create(byte id) {
        PacketFactory factory = this.pool[id & 0xFF];
        if (factory != null) {
            return Optional.of(factory.create());
        }
        return Optional.empty();
    }

    public void sendPacket(@NonNull Packet packet, String dest, int port) {
        packet.encode();
        this.networkStatsService.recordSent(this.udpServerSocket.writePacket(packet.buffer, dest, port));
    }
}
