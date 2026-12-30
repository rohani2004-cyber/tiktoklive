package com.example.tiktoklive;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class LiveActions {
    private volatile MinecraftServer server;
    private volatile UUID target;
    private volatile Config config;

    public void bind(ServerPlayer player) {
        server = player.getServer();
        target = player.getUUID();
    }

    public Config config() {
        if (config == null) reload();
        return config;
    }

    public void reload() { config = Config.load(); }

    public void status(String message) {
        run(p -> p.sendSystemMessage(Component.literal("[TikTok] " + message)));
    }

    public void gift(String user, String nickname, String gift, int count) {
        Config c = config();
        List<String> commands = c.defaultGift;
        for (var entry : c.gifts.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(gift.trim())) commands = entry.getValue();
        }
        String u = clean(user), n = clean(nickname), g = clean(gift);
        int times = Math.max(1, Math.min(count, c.maxRepeat));
        status(n + " (@" + u + ") mengirim " + g + " x" + count);
        execute(commands, u, n, g, count, times);
    }

    public void follow(String user, String nickname) {
        String u = clean(user), n = clean(nickname);
        status(n + " (@" + u + ") baru follow!");
        execute(config().follow, u, n, "", 1, 1);
    }

    private void execute(List<String> commands, String user, String nick, String gift, int count, int times) {
        run(player -> {
            CommandSourceStack source = player.createCommandSourceStack()
                .withPermission(4).withSuppressedOutput();
            for (int i = 0; i < times; i++) {
                for (String raw : commands) {
                    String command = raw.replace("{user}", user).replace("{nickname}", nick)
                        .replace("{gift}", gift).replace("{count}", String.valueOf(count));
                    player.getServer().getCommands().performPrefixedCommand(source, command);
                }
            }
        });
    }

    private void run(Consumer<ServerPlayer> action) {
        MinecraftServer s = server;
        if (s == null) return;
        s.execute(() -> {
            ServerPlayer p = s.getPlayerList().getPlayer(target);
            if (p != null) action.accept(p);
        });
    }

    // Nama penonton tidak boleh bisa menyisipkan perintah
    private static String clean(String text) {
        String s = text.replaceAll("[^\\p{L}\\p{N} _.\\-]", "").trim();
        if (s.isEmpty()) return "penonton";
        return s.length() > 24 ? s.substring(0, 24) : s;
    }
}
