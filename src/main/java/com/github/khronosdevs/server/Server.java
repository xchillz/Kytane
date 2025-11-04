package com.github.khronosdevs.server;

import com.github.khronosdevs.item.ItemFactory;
import com.github.khronosdevs.logger.MainLogger;
import lombok.Data;
import lombok.Getter;

@Data
public final class Server {

    @Getter
    private static Server instance;

    private final MainLogger mainLogger;
    private boolean running = true;

    private void tick() {
        final long tickRate = 50;
        while (this.running) {
            long startTime = System.currentTimeMillis();

            // TODO: Add server tick logic.

            long elapsed = System.currentTimeMillis() - startTime;
            long sleep = tickRate - elapsed;
            if (sleep > 0) {
                try {
                    Thread.sleep(sleep);
                } catch (InterruptedException ignored) {}
            }
        }
    }

    public void start() {
        if (instance != null) {
            throw new IllegalStateException("Server is already running.");
        }
        instance = this;

        ItemFactory.init();
        this.tick();
    }

    public void stop() {
        this.running = false;
    }
}
