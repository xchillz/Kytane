package com.github.khronosdevs.server;

import com.github.khronosdevs.logger.MainLogger;
import lombok.Data;
import lombok.Getter;

@Data
public final class Server {

    @Getter
    private static Server instance;

    private final MainLogger mainLogger;

    private void tick() {
        while (true) {}
    }

    public void start() {
        if (instance != null) {
            throw new IllegalStateException("Server is already running.");
        }

        this.tick();
    }

    public void stop() {}
}
