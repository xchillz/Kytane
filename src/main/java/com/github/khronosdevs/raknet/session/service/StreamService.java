package com.github.khronosdevs.raknet.session.service;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.binary.Binary;
import com.github.khronosdevs.raknet.protocol.EncapsulatedPacket;
import com.github.khronosdevs.raknet.server.RakNetServer;
import com.github.khronosdevs.raknet.session.Session;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
public final class StreamService {

    private final RakNetServer server;

    public void streamInvalid(@NonNull String identifier) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_INVALID_SESSION,
                new byte[]{(byte) (identifier.length() & 0xff)},
                identifier.getBytes(StandardCharsets.UTF_8));
        this.server.pushThreadToMainPacket(buffer);
    }

    public void streamOpen(@NonNull Session session) {
        String identifier = session.getAddress() + ":" + session.getPort();
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_OPEN_SESSION,
                new byte[]{(byte) (identifier.length() & 0xff)},
                identifier.getBytes(StandardCharsets.UTF_8),
                new byte[]{(byte) (session.getAddress().length() & 0xff)},
                session.getAddress().getBytes(StandardCharsets.UTF_8),
                Binary.writeShort(session.getPort()),
                Binary.writeLong(session.getId()));
        this.server.pushThreadToMainPacket(buffer);
    }

    public void streamACK(@NonNull String identifier, int identifierACK) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_ACK_NOTIFICATION,
                new byte[]{(byte) (identifier.length() & 0xff)},
                identifier.getBytes(StandardCharsets.UTF_8),
                Binary.writeInt(identifierACK));
        this.server.pushThreadToMainPacket(buffer);
    }

    public void streamOption(@NonNull String name, @NonNull String value) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_SET_OPTION,
                new byte[]{(byte) (name.length() & 0xff)},
                name.getBytes(StandardCharsets.UTF_8),
                value.getBytes(StandardCharsets.UTF_8));
        this.server.pushThreadToMainPacket(buffer);
    }

    public void streamRAW(@NonNull String address, int port, byte[] payload) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_RAW,
                new byte[]{(byte) (address.length() & 0xff)},
                address.getBytes(StandardCharsets.UTF_8),
                Binary.writeShort(port),
                payload);
        this.server.pushThreadToMainPacket(buffer);
    }

    public void streamEncapsulated(@NonNull Session session, @NonNull EncapsulatedPacket packet, int flags) {
        String id = session.getAddress() + ":" + session.getPort();
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_ENCAPSULATED,
                new byte[]{(byte) (id.length() & 0xFF)},
                id.getBytes(StandardCharsets.UTF_8),
                new byte[]{(byte) (flags & 0xFF)},
                packet.toBinary(true));
        this.server.pushThreadToMainPacket(buffer);
    }

    public void streamClose(@NonNull String identifier, @NonNull String reason) {
        byte[] buffer = Binary.appendBytes(
                RakNet.PACKET_CLOSE_SESSION,
                new byte[]{(byte) identifier.length()},
                identifier.getBytes(StandardCharsets.UTF_8),
                new byte[]{(byte) reason.length()},
                reason.getBytes(StandardCharsets.UTF_8));
        this.server.pushThreadToMainPacket(buffer);
    }
}
