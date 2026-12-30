package com.example.tiktoklive;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

@Mod("tiktoklive")
public class TikTokMod {
    private final LiveActions actions = new LiveActions();
    private final TikFinityClient client = new TikFinityClient(actions);

    public TikTokMod() {
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> client.disconnect());
    }

    private void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("tiktok")
            .requires(s -> s.hasPermission(2))
            .then(Commands.literal("connect").executes(c -> {
                actions.bind(c.getSource().getPlayerOrException());
                actions.reload();
                client.connect(actions.config().url);
                c.getSource().sendSuccess(() -> Component.literal("[TikTok] Menghubungkan ke TikFinity..."), false);
                return 1;
            }))
            .then(Commands.literal("disconnect").executes(c -> {
                client.disconnect();
                c.getSource().sendSuccess(() -> Component.literal("[TikTok] Terputus."), false);
                return 1;
            }))
            .then(Commands.literal("reload").executes(c -> {
                actions.reload();
                c.getSource().sendSuccess(() -> Component.literal("[TikTok] Config dimuat ulang."), false);
                return 1;
            }))
            // /tiktok test <jumlah> <nama gift>
            .then(Commands.literal("test")
                .then(Commands.argument("jumlah", IntegerArgumentType.integer(1, 100))
                    .then(Commands.argument("gift", StringArgumentType.greedyString()).executes(c -> {
                        actions.bind(c.getSource().getPlayerOrException());
                        actions.gift("penonton_tes", "Penonton Tes",
                            StringArgumentType.getString(c, "gift"),
                            IntegerArgumentType.getInteger(c, "jumlah"));
                        return 1;
                    })))));
    }
}
