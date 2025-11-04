package com.github.khronosdevs.raknet.protocol.impl;

import com.github.khronosdevs.raknet.RakNet;
import com.github.khronosdevs.raknet.protocol.Packet;
import com.github.khronosdevs.raknet.protocol.PacketFactory;
import lombok.NonNull;

public class UnconnectedPongPacket extends Packet {

    public static final byte ID = (byte) 0x1c;

    @Override
    public byte getId() {
        return ID;
    }

    public long pingID;
    public long serverID;
    public String serverName;

    @Override
    public void encode() {
        super.encode();
        this.putLong(this.pingID);
        this.putLong(this.serverID);
        this.put(RakNet.MAGIC);
        this.putString(this.serverName);
    }

    @Override
    public void decode() {
        super.decode();
        this.pingID = this.getLong();
        this.serverID = this.getLong();
        this.offset += 16;
        this.serverName = this.getString();
    }

    public static final class Factory implements PacketFactory {

        @Override
        public @NonNull Packet create() {
            return new UnconnectedPongPacket();
        }
    }
}
