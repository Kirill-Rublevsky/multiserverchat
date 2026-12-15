package ru.ovenquill.globalchat;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import java.util.concurrent.ConcurrentHashMap;
import ru.ovenquill.globalchat.protocol.ChatName;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

final class TabNameResolver {
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();
    private record Sample(ServerConnection source, int ticks, long received) {}
    private final ConcurrentHashMap<Player, Sample> times = new ConcurrentHashMap<>();

    void update(Player player, ServerConnection source, int ticks) {
        times.put(player, new Sample(source, ticks, System.nanoTime()));
        if (!player.isActive()) remove(player);
    }

    void remove(Player player) { times.remove(player); }

    Component coloredUsername(Player player) {
        Component tabName = player.getTabList().getEntry(player.getUniqueId())
                .flatMap(entry -> entry.getDisplayNameComponent()).orElse(Component.text(player.getUsername()));
        TextColor color = findUsernameColor(tabName, player.getUsername(), null);
        Sample sample = times.get(player);
        int ticks = sample != null && System.nanoTime() - sample.received() < 150_000_000_000L
                && player.getCurrentServer().orElse(null) == sample.source() ? sample.ticks() : -1;
        return ChatName.decorate(Component.text(player.getUsername()).color(color), player.getUsername(), ticks);
    }
    private TextColor findUsernameColor(Component component, String username, TextColor inherited) {
        TextColor effective = component.color() == null ? inherited : component.color();
        for (Component child : component.children()) {
            if (PLAIN.serialize(child).contains(username)) {
                TextColor found = findUsernameColor(child, username, effective);
                if (found != null) return found;
            }
        }
        return PLAIN.serialize(component).contains(username) ? effective : null;
    }
}
