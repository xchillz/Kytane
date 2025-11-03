package com.github.khronosdevs.server;

import com.github.khronosdevs.logger.MainLogger;
import lombok.Data;

@Data
public final class Server {

    private final MainLogger mainLogger;

    private void tick() {
        while (true) {}
    }

    public void start() {}

    public void stop() {}
}
