package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

import java.net.InetSocketAddress;

public final class ClientHandshakeDataPacket extends Packet {

    public static final byte ID = (byte) 0x13;

    @Override
    public byte getId() {
        return ID;
    }

    public String address;
    public int port;
    public final InetSocketAddress[] systemAddresses = new InetSocketAddress[10];

    public long sendPing;
    public long sendPong;

    @Override
    public void encode() {
    }

    @Override
    public void decode() {
        super.decode();
        InetSocketAddress addr = this.getAddress();
        this.address = addr.getHostString();
        this.port = addr.getPort();

        for (int i = 0; i < 10; i++) {
            this.systemAddresses[i] = this.getAddress();
        }

        this.sendPing = this.getLong();
        this.sendPong = this.getLong();
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new ClientHandshakeDataPacket();
        }
    }
}
