package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

public final class OpenConnectionReplyOne extends Packet {

    public static final byte ID = (byte) 0x06;

    @Override
    public byte getId() {
        return ID;
    }

    public long serverID;
    public short mtuSize;

    @Override
    public void encode() {
        super.encode();
        this.put(RakNet.MAGIC);
        this.putLong(this.serverID);
        this.putByte((byte) 0); //server security
        this.putShort(this.mtuSize);
    }

    @Override
    public void decode() {
        super.decode();
        this.offset += 16; //skip magic bytes
        this.serverID = this.getLong();
        this.getByte(); //skip security
        this.mtuSize = this.getSignedShort();
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new OpenConnectionReplyOne();
        }
    }
}
