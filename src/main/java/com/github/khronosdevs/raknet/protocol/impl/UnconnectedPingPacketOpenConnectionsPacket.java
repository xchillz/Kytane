package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

public final class UnconnectedPingPacketOpenConnectionsPacket extends UnconnectedPingPacket {

    public static final byte ID = (byte) 0x02;

    @Override
    public byte getId() {
        return ID;
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new UnconnectedPingPacketOpenConnectionsPacket();
        }
    }
}
