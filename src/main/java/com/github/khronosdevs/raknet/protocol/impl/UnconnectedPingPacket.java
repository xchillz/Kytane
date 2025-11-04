package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

public class UnconnectedPingPacket extends Packet {

    public static final byte ID = (byte) 0x01;

    @Override
    public byte getId() {
        return ID;
    }

    public long pingID;

    @Override
    public void encode() {
        super.encode();
        this.putLong(this.pingID);
        this.put(RakNet.MAGIC);
    }

    @Override
    public void decode() {
        super.decode();
        this.pingID = this.getLong();
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new UnconnectedPingPacket();
        }
    }
}
