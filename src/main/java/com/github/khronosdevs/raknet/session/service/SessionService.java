package com.github.khronosdevs.raknet.session.service;

import com.github.khronosdevs.logger.ThreadedLogger;
import com.github.khronosdevs.raknet.session.Session;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
public final class SessionService {

    private final Map<String, Session> sessions = new HashMap<>();
    private final StreamService streamService;
    private final PacketService packetService;
    @Getter
    private final ThreadedLogger logger;
    @Getter
    private final int port;
    @Getter
    private final long serverId;

    public Session getSession(String identifier) {
        return this.sessions.get(identifier);
    }

    public Session getSession(String ip, int port) {
        String id = ip + ":" + port;
        return sessions.computeIfAbsent(id, key -> {
            Session session = new Session(this.streamService, this, this.packetService, ip, port);
            logger.debug("Created new session for " + key);
            return session;
        });
    }

    public void removeSession(Session session, String reason) throws Exception {
        String id = session.getAddress() + ":" + session.getPort();
        if (sessions.remove(id) != null) {
            session.close();
            streamService.streamClose(id, reason);
        }
    }

    public boolean existsSession(String identifier) {
        return this.sessions.containsKey(identifier);
    }

    public Collection<Session> getAllSessions() {
        return sessions.values();
    }

    public void tick(long now) throws Exception {
        for (Session session : new ArrayList<>(sessions.values())) {
            session.update(now);
        }
    }
}
