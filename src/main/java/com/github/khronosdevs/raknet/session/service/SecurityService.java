package com.github.khronosdevs.raknet.session.service;

import com.github.khronosdevs.logger.ThreadedLogger;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public final class SecurityService {

    private final Map<String, Long> blocked = new HashMap<>();
    private final Map<String, Integer> ipSec = new HashMap<>();
    private final ThreadedLogger logger;

    @Getter
    private final int packetLimit = 200;

    public boolean isBlocked(String address) {
        Long timeout = this.blocked.get(address);
        if (timeout == null) {
            return false;
        }
        if (timeout <= System.currentTimeMillis()) {
            this.blocked.remove(address);
            this.logger.info("Unblocked " + address);
            return false;
        }
        return true;
    }

    public void block(String address, int seconds) {
        long until = System.currentTimeMillis() + (seconds * 1000L);
        this.blocked.put(address, until);
        this.logger.info("Blocked " + address + " for " + seconds + "s");
    }

    public void registerPacket(String ip) {
        this.ipSec.merge(ip, 1, Integer::sum);
    }

    public void checkLimit() {
        for (Map.Entry<String, Integer> entry : ipSec.entrySet()) {
            String ip = entry.getKey();
            int count = entry.getValue();

            if (count > packetLimit) {
                block(ip, 300);
                logger.warn("IP " + ip + " exceeded packet limit (" + count + "/" + packetLimit + ")");
            }
        }

        this.reset();
    }

    private void reset() {
        this.ipSec.clear();
    }
}
