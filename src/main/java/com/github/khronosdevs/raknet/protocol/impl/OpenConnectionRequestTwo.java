package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

import java.net.InetSocketAddress;

public final class OpenConnectionRequestTwo extends Packet {

    public static final byte ID = (byte) 0x07;

    @Override
    public byte getId() {
        return ID;
    }

    public long clientID;
    public String serverAddress;
    public int serverPort;
    public short mtuSize;

    @Override
    public void encode() {
        super.encode();
        this.put(RakNet.MAGIC);
        this.putAddress(this.serverAddress, this.serverPort);
        this.putShort(this.mtuSize);
        this.putLong(this.clientID);
    }

    @Override
    public void decode() {
        super.decode();
        this.offset += 16; //skip magic bytes
        InetSocketAddress address = this.getAddress();
        this.serverAddress = address.getHostString();
        this.serverPort = address.getPort();
        this.mtuSize = this.getSignedShort();
        this.clientID = this.getLong();
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new OpenConnectionRequestTwo();
        }
    }
}
