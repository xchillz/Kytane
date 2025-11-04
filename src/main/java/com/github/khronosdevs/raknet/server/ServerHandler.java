package com.github.khronosdevs.raknet.server;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.binary.Binary;
import com.github.khronosdevs.raknet.protocol.EncapsulatedPacket;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
public final class ServerHandler {

    private final RakNetServer server;
    private final ServerInstance instance;

    public void sendEncapsulated(String identifier, EncapsulatedPacket packet) {
        this.sendEncapsulated(identifier, packet, RakNet.PRIORITY_NORMAL);
    }

    public void sendEncapsulated(@NonNull String identifier, @NonNull EncapsulatedPacket packet, int flags) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_ENCAPSULATED,
                new byte[]{(byte) (identifier.length() & 0xff)},
                identifier.getBytes(StandardCharsets.UTF_8),
                new byte[]{(byte) (flags & 0xff)},
                packet.toBinary(true));
        this.server.pushMainToThreadPacket(buffer);
    }

    public void sendRaw(@NonNull String address, int port, byte[] payload) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_RAW,
                new byte[]{(byte) (address.length() & 0xff)},
                address.getBytes(StandardCharsets.UTF_8),
                Binary.writeShort(port),
                payload);
        this.server.pushMainToThreadPacket(buffer);
    }

    public void closeSession(@NonNull String identifier, @NonNull String reason) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_CLOSE_SESSION,
                new byte[]{(byte) (identifier.length() & 0xff)},
                identifier.getBytes(StandardCharsets.UTF_8),
                new byte[]{(byte) (reason.length() & 0xff)},
                reason.getBytes(StandardCharsets.UTF_8));
        this.server.pushMainToThreadPacket(buffer);
    }

    public void sendOption(@NonNull String name, @NonNull String value) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_SET_OPTION,
                new byte[]{(byte) (name.length() & 0xff)},
                name.getBytes(StandardCharsets.UTF_8),
                value.getBytes(StandardCharsets.UTF_8));
        this.server.pushMainToThreadPacket(buffer);
    }

    public void blockAddress(@NonNull String address, int timeout) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_BLOCK_ADDRESS,
                new byte[]{(byte) (address.length() & 0xff)},
                address.getBytes(StandardCharsets.UTF_8),
                Binary.writeInt(timeout));
        this.server.pushMainToThreadPacket(buffer);
    }

    public void shutdown() {
        this.server.pushMainToThreadPacket(new byte[]{RakNet.PACKET_SHUTDOWN});
        synchronized (this) {
            try {
                this.wait(20);
            } catch (InterruptedException ignored) {}
        }
        try {
            this.server.join();
        } catch (InterruptedException ignored) {}
    }

    public void emergencyShutdown() {
        this.server.pushMainToThreadPacket(new byte[]{RakNet.PACKET_EMERGENCY_SHUTDOWN});
    }

    private void invalidSession(@NonNull String identifier) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_INVALID_SESSION,
                new byte[]{(byte) (identifier.length() & 0xff)},
                identifier.getBytes(StandardCharsets.UTF_8));
        this.server.pushMainToThreadPacket(buffer);
    }

    public boolean handlePacket() {
        byte[] packet = this.server.readThreadToMainPacket();
        if (packet == null || packet.length == 0) {
            return false;
        }

        byte id = packet[0];
        int offset = 1;
        if (id == RakNet.PACKET_ENCAPSULATED) {
            int len = packet[offset++];
            String identifier = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            offset += len;
            int flags = packet[offset++];
            byte[] buffer = Binary.subBytes(packet, offset);
            this.instance.handleEncapsulated(identifier, EncapsulatedPacket.fromBinary(buffer, true), flags);
            return true;
        }

        if (id == RakNet.PACKET_RAW) {
            int len = packet[offset++];
            String address = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            offset += len;
            int port = Binary.readShort(Binary.subBytes(packet, offset, 2)) & 0xffff;
            offset += 2;
            byte[] payload = Binary.subBytes(packet, offset);
            this.instance.handleRaw(address, port, payload);
            return true;
        }

        if (id == RakNet.PACKET_SET_OPTION) {
            int len = packet[offset++];
            String name = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            offset += len;
            String value = new String(Binary.subBytes(packet, offset), StandardCharsets.UTF_8);
            this.instance.handleOption(name, value);
            return true;
        }

        if (id == RakNet.PACKET_OPEN_SESSION) {
            int len = packet[offset++];
            String identifier = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            offset += len;
            len = packet[offset++];
            String address = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            offset += len;
            int port = Binary.readShort(Binary.subBytes(packet, offset, 2)) & 0xffff;
            offset += 2;
            long clientID = Binary.readLong(Binary.subBytes(packet, offset, 8));
            this.instance.openSession(identifier, address, port, clientID);
            return true;
        }

        if (id == RakNet.PACKET_CLOSE_SESSION) {
            int len = packet[offset++];
            String identifier = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            offset += len;
            len = packet[offset++];
            String reason = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            this.instance.closeSession(identifier, reason);
            return true;
        }

        if (id == RakNet.PACKET_INVALID_SESSION) {
            int len = packet[offset++];
            String identifier = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            this.instance.closeSession(identifier, "Invalid session");
            return true;
        }

        if (id == RakNet.PACKET_ACK_NOTIFICATION) {
            int len = packet[offset++];
            String identifier = new String(Binary.subBytes(packet, offset, len), StandardCharsets.UTF_8);
            offset += len;
            int identifierACK = Binary.readInt(Binary.subBytes(packet, offset, 4));
            this.instance.notifyACK(identifier, identifierACK);
            return true;
        }

        return true;
    }
}
