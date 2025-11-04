package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

import java.net.InetSocketAddress;

public final class OpenConnectionReplyTwo extends Packet {

    public static final byte ID = (byte) 0x08;

    @Override
    public byte getId() {
        return ID;
    }

    public long serverID;
    public String clientAddress;
    public int clientPort;
    public short mtuSize;

    @Override
    public void encode() {
        super.encode();
        this.put(RakNet.MAGIC);
        this.putLong(this.serverID);
        this.putAddress(this.clientAddress, this.clientPort);
        this.putShort(this.mtuSize);
        this.putByte((byte) 0); //server security
    }

    @Override
    public void decode() {
        super.decode();
        this.offset += 16; //skip magic bytes
        this.serverID = this.getLong();
        InetSocketAddress address = this.getAddress();
        this.clientAddress = address.getHostString();
        this.clientPort = address.getPort();
        this.mtuSize = this.getSignedShort();
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new OpenConnectionReplyTwo();
        }
    }
}
