package ru.ovenquill.globalchat.protocol;

// SignedPayload authenticates both fields. An empty text only updates the cache.
public record ChatFrame(int ticks, String text) {
    private static final String MARK = "\0oq1:";
    public String encode() {
        return MARK + ticks + ":" + text;
    }

    public static ChatFrame decode(String raw) {
        if (!raw.startsWith(MARK)) return new ChatFrame(-1, raw);
        int end = raw.indexOf(':', MARK.length());
        if (end < 0) throw new IllegalArgumentException("Missing frame separator");
        int ticks = Integer.parseInt(raw.substring(MARK.length(), end));
        if (ticks < -1) throw new IllegalArgumentException("Invalid play time");
        return new ChatFrame(ticks, raw.substring(end + 1));
    }
}
