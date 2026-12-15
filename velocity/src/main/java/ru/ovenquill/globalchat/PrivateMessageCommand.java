package ru.ovenquill.globalchat;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

final class PrivateMessageCommand implements SimpleCommand {
    private final GlobalChatPlugin plugin;
    private final ChatFormatter formatter = new ChatFormatter();
    private final TabNameResolver tabNames;
    PrivateMessageCommand(GlobalChatPlugin plugin) { this.plugin = plugin; this.tabNames = plugin.names(); }

    @Override public void execute(Invocation invocation) {
        if (!(invocation.source() instanceof Player sender)) {
            invocation.source().sendMessage(formatter.system(plugin.configs().message("private-player-only"))); return;
        }
        String[] args = invocation.arguments();
        boolean reply = invocation.alias().equalsIgnoreCase("r");
        String message = body(reply, args);
        if (message.isEmpty()) {
            sender.sendMessage(formatter.system(plugin.configs().message(reply ? "reply-usage" : "private-usage")));
            return;
        }
        Player recipient;
        if (reply) {
            var id = plugin.replies.target(sender.getUniqueId());
            recipient = id == null ? null : plugin.proxy().getPlayer(id).orElse(null);
        } else {
            recipient = plugin.proxy().getPlayer(args[0]).orElse(null);
        }
        if (recipient == null || !recipient.isActive()) {
            sender.sendMessage(reply ? formatter.system(plugin.configs().message("reply-unavailable"))
                    : formatter.system(plugin.configs().message("private-not-found"), "player", args[0]));
            return;
        }
        if (recipient.getUniqueId().equals(sender.getUniqueId())) { sender.sendMessage(formatter.system(plugin.configs().message("private-self"))); return; }
        int max = plugin.configs().config().maxLength();
        if (message.codePointCount(0, message.length()) > max) { sender.sendMessage(formatter.system(plugin.configs().message("too-long"), "max", String.valueOf(max))); return; }
        if (message.codePoints().anyMatch(cp -> Character.isISOControl(cp) && cp != '\t')) { sender.sendMessage(formatter.system(plugin.configs().message("private-invalid"))); return; }
        recipient.sendMessage(formatter.privateIncoming(plugin.configs().message("private-incoming"), tabNames.coloredUsername(sender), message));
        plugin.replies.received(recipient.getUniqueId(), sender.getUniqueId());
        sender.sendMessage(formatter.privateOutgoing(plugin.configs().message("private-outgoing"), tabNames.coloredUsername(recipient), message));
    }

    static String body(boolean reply, String[] args) {
        if (!reply && args.length < 2) return "";
        return String.join(" ", reply ? args : Arrays.copyOfRange(args, 1, args.length)).strip();
    }

    @Override public List<String> suggest(Invocation invocation) {
        if (invocation.alias().equalsIgnoreCase("r") || invocation.arguments().length > 1) return List.of();
        String prefix = invocation.arguments().length == 0 ? "" : invocation.arguments()[0].toLowerCase(Locale.ROOT);
        return plugin.proxy().getAllPlayers().stream().map(Player::getUsername)
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(prefix)).sorted().toList();
    }
}
