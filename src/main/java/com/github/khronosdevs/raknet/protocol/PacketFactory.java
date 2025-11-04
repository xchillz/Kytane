package com.github.khronosdevs.raknet.protocol;

/**
 * A factory to create new packet instances
 */
public interface PacketFactory {
    /**
     * Creates the packet
     */
    Packet create();
}
