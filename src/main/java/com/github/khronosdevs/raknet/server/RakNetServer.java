package com.github.khronosdevs.raknet.server;

import com.github.khronosdevs.logger.ThreadedLogger;
import com.github.khronosdevs.raknet.session.service.SessionServiceCoordinator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.concurrent.ConcurrentLinkedQueue;

@RequiredArgsConstructor @Getter
public final class RakNetServer extends Thread {

    private final ThreadedLogger logger;
    private final String interfaz;
    private final int port;

    private final ConcurrentLinkedQueue<byte[]> externalQueue = new ConcurrentLinkedQueue<>();
    private final ConcurrentLinkedQueue<byte[]> internalQueue = new ConcurrentLinkedQueue<>();

    public void pushMainToThreadPacket(byte[] data) {
        this.internalQueue.add(data);
    }

    public byte[] readMainToThreadPacket() {
        return this.internalQueue.poll();
    }

    public void pushThreadToMainPacket(byte[] data) {
        this.externalQueue.add(data);
    }

    public byte[] readThreadToMainPacket() {
        return this.externalQueue.poll();
    }

    @Override
    public void run() {
        this.setName(String.format("RakNet Thread #%d", Thread.currentThread().threadId()));
        UDPServerSocket udpServerSocket = new UDPServerSocket(this.logger);
        udpServerSocket.start(this.interfaz, this.port);
        SessionServiceCoordinator sessionServiceCoordinator = new SessionServiceCoordinator(this, udpServerSocket);
        try {
            sessionServiceCoordinator.start();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
