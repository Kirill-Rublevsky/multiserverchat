package ru.ovenquill.globalchat;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

final class ReplyTargets {
    private final ConcurrentHashMap<UUID, UUID> incoming = new ConcurrentHashMap<>();

    void received(UUID recipient, UUID sender) { incoming.put(recipient, sender); }
    UUID target(UUID player) { return incoming.get(player); }

    void disconnect(UUID player) {
        incoming.remove(player);
        incoming.values().removeIf(player::equals);
    }
}
