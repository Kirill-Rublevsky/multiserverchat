package ru.ovenquill.globalchat;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReplyTargetsTest {
    @Test void incomingOnlyAndNoFallbackAfterQuit() {
        var replies = new ReplyTargets();
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        assertNull(replies.target(a));
        replies.received(a, b);
        replies.received(c, a);
        assertEquals(b, replies.target(a));
        replies.received(a, c);
        assertEquals(c, replies.target(a));
        assertEquals(a, replies.target(c));
        replies.disconnect(c);
        assertNull(replies.target(a));
        assertNull(replies.target(c));
    }

    @Test void replyKeepsFirstWord() {
        assertEquals("Привет", PrivateMessageCommand.body(true, new String[]{"Привет"}));
        assertEquals("Я тут", PrivateMessageCommand.body(true, new String[]{"Я", "тут"}));
        assertEquals("Я тут", PrivateMessageCommand.body(false, new String[]{"Alex", "Я", "тут"}));
        assertEquals("", PrivateMessageCommand.body(true, new String[0]));
    }
}
