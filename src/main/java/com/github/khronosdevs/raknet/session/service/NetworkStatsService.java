package com.github.khronosdevs.raknet.session.service;

import lombok.NonNull;

public final class NetworkStatsService {

    private long sent;
    private long received;
    private long lastMeasure = System.currentTimeMillis();

    public void recordSent(int bytes) {
        this.sent += bytes;
    }

    public void recordReceived(int bytes) {
        this.received += bytes;
    }

    public void reset() {
        this.sent = 0;
        this.received = 0;
        this.lastMeasure = System.currentTimeMillis();
    }

    public @NonNull String getFormattedBandwidth() {
        double diff = Math.max(5d, (double) (System.currentTimeMillis() - this.lastMeasure));
        String formattedBandwidth = this.sent / diff + ";" + this.received / diff;
        this.reset();

        return formattedBandwidth;
    }
}
