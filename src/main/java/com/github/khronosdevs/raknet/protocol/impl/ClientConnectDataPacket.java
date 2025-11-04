package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

public final class ClientConnectDataPacket extends Packet {

    public static final byte ID = (byte) 0x09;

    @Override
    public byte getId() {
        return ID;
    }

    public long clientID;
    public long sendPing;
    public boolean useSecurity = false;

    @Override
    public void encode() {
        super.encode();
        this.putLong(this.clientID);
        this.putLong(this.sendPing);
        this.putByte((byte) (this.useSecurity ? 1 : 0));
    }

    @Override
    public void decode() {
        super.decode();
        this.clientID = this.getLong();
        this.sendPing = this.getLong();
        this.useSecurity = this.getByte() > 0;
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new ClientConnectDataPacket();
        }
    }
}
