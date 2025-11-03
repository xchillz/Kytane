package com.github.khronosdevs.logger;

import lombok.NonNull;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public final class MainLogger extends Thread {
    private final BlockingQueue<String> queue = new LinkedBlockingQueue<>();
    private final boolean ansiEnabled;
    private volatile boolean running = true;

    public MainLogger(boolean enableAnsi) {
        this.ansiEnabled = enableAnsi;
        this.start();
    }

    public void info(String msg) {
        this.log("INFO", msg);
    }

    public void warn(String msg) {
        log("WARN", msg);
    }
    public void error(String msg) {
        log("ERROR", msg);
    }
    public void debug(String msg) {
        log("DEBUG", msg);
    }

    public void log(String level, String message) {
        String formatted = String.format("[%s] %s", level, message);
        try {
            queue.put(ansiEnabled ? colorize(level, formatted) : formatted);
        } catch (InterruptedException ignored) {}
    }

    private String colorize(@NonNull String level, String msg) {
        if (level.equals("INFO")) {
            return "\u001B[37m" + msg + "\u001B[0m";
        } else if (level.equals("WARN")) {
            return "\u001B[33m" + msg + "\u001B[0m";
        } else if (level.equals("ERROR")) {
            return "\u001B[31m" + msg + "\u001B[0m";
        } else if (level.equals("DEBUG")) {
            return "\u001B[90m" + msg + "\u001B[0m";
        }
        return msg;
    }

    @Override
    public void run() {
        while (running) {
            try {
                String msg = queue.take();
                System.out.println(msg);
            } catch (InterruptedException ignored) {}
        }
    }

    public void shutdown() {
        running = false;
    }
}
