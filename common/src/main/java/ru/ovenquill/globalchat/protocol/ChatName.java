package ru.ovenquill.globalchat.protocol;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.TextColor;

public final class ChatName {
    private ChatName() {}

    public static Component decorate(Component name, String username, int ticks) {
        int minutes = ticks / 1200;
        String time = ticks < 0 ? "нет данных" : minutes / 60 + " ч " + minutes % 60 + " мин";
        Component tip = Component.text("Наиграно на сервере ", TextColor.color(0xA8E6CF))
                .append(Component.text(time, TextColor.color(0xF5F5F5)));
        return name.clickEvent(ClickEvent.suggestCommand("/tell " + username + " ")).hoverEvent(tip);
    }
}
