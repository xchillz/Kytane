package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.protocol.DataPacket;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

public final class DataPacketThree extends DataPacket {

    public static final byte ID = (byte) 0x83;

    @Override
    public byte getId() {
        return ID;
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new DataPacketThree();
        }
    }
}
