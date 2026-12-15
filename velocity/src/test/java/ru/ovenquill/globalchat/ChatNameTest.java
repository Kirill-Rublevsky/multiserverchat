package ru.ovenquill.globalchat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import ru.ovenquill.globalchat.protocol.ChatName;
import ru.ovenquill.globalchat.protocol.ChatFrame;
import static org.junit.jupiter.api.Assertions.*;

class ChatNameTest {
    @Test void timeAndClick() {
        var name = ChatName.decorate(Component.text("Alex", NamedTextColor.RED), "Alex", 90000);
        assertEquals(NamedTextColor.RED, name.color());
        assertEquals(ClickEvent.suggestCommand("/tell Alex "), name.clickEvent());
        assertEquals("Наиграно на сервере 1 ч 15 мин", plain((Component)name.hoverEvent().value()));
        var formatter = new ChatFormatter();
        check(formatter.privateIncoming("[ЛС] <sender> → Вы: <message>", name, "hello"), false);
        check(formatter.privateOutgoing("[ЛС] Вы → <recipient>: <message>", name, "hello"), false);
        var config = new GlobalChatConfig(true, "!", "[G]", "<#C8A2FF>{player} » {message}",
                true, true, 256, 3, true, 10, "secret-long-enough", 30, true, "", false);
        check(formatter.chat(config, name, "hub", "hello"), false);
    }

    private String plain(Component c) { return PlainTextComponentSerializer.plainText().serialize(c); }

    private void check(Component c, boolean inherited) {
        boolean clickable = inherited || c.clickEvent() != null;
        if (c instanceof net.kyori.adventure.text.TextComponent text) {
            if (text.content().contains("Alex")) assertTrue(clickable);
            if (text.content().contains("hello")) assertFalse(clickable);
        }
        for (var child : c.children()) check(child, clickable);
    }

    @Test void frames() {
        for (String text : new String[]{"", "!!тест: 123 🌍"}) {
            var frame = new ChatFrame(90000, text);
            assertEquals(frame, ChatFrame.decode(frame.encode()));
        }
        assertEquals(new ChatFrame(-1,"!old"), ChatFrame.decode("!old"));
        assertTrue(plain((Component)ChatName.decorate(Component.text("Alex"), "Alex", -1)
                .hoverEvent().value()).contains("нет данных"));
    }
}
