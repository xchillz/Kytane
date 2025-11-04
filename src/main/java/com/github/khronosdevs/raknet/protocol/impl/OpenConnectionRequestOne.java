package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

public final class OpenConnectionRequestOne extends Packet {

    public static final byte ID = (byte) 0x05;

    @Override
    public byte getId() {
        return ID;
    }

    public byte protocol = RakNet.PROTOCOL;
    public short mtuSize;

    @Override
    public void encode() {
        super.encode();
        this.put(RakNet.MAGIC);
        this.putByte(this.protocol);
        this.put(new byte[this.mtuSize - 18]);
    }

    @Override
    public void decode() {
        super.decode();
        this.offset += 16; //skip magic bytes
        this.protocol = this.getByte();
        this.mtuSize = (short) (this.get().length + 18);
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new OpenConnectionRequestOne();
        }
    }
}
