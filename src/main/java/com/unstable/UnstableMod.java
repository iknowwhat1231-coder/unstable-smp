package com.unstable;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

import com.mojang.brigadier.context.CommandContext;

public class UnstableMod implements ModInitializer {

    public static final String MOD_ID = "unstable-smp";
    public static final Identifier DEATH_ID = Identifier.of("unstable", "death");
    public static final SoundEvent DEATH_SOUND =
            Registry.register(Registries.SOUND_EVENT, DEATH_ID, SoundEvent.of(DEATH_ID));

    /** Level name that triggers the arena build when the server starts. */
    private static final String ARENA_WORLD_NAME = "unstable_smp";

    @Override
    public void onInitialize() {
        BotManager.init();

        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (ARENA_WORLD_NAME.equalsIgnoreCase(server.getSaveProperties().getLevelName())) {
                Arena.build(server);
            }
        });

        // Human death: kill every bot. Bot death: track waves.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof ServerPlayerEntity player)) return;
            MinecraftServer server = player.getServer();
            if (server == null) return;
            String name = player.getName().getString();
            if (name.matches(BotManager.BOT_PREFIX + "\\d+")) {
                BotManager.onBotDeath(server, name);
                return;
            }
            BotManager.killAll(server);
            BotManager.wave = 0;
            playDeathSound(player);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(literal("unstable")
                        .requires(src -> src.hasPermissionLevel(2))
                        .then(literal("bots")
                                .then(argument("count", IntegerArgumentType.integer(BotManager.MIN_BOTS, BotManager.MAX_BOTS))
                                        .executes(ctx -> reply(ctx.getSource(),
                                                BotManager.spawn(ctx.getSource().getServer(),
                                                        IntegerArgumentType.getInteger(ctx, "count"))))))
                        .then(literal("wave")
                                .then(literal("1").executes(ctx -> reply(ctx.getSource(),
                                        BotManager.startWave(ctx.getSource().getServer(), 1))))
                                .then(literal("2").executes(ctx -> reply(ctx.getSource(),
                                        BotManager.startWave(ctx.getSource().getServer(), 2))))
                                .then(literal("stop").executes(ctx -> {
                                    BotManager.stopWaves(ctx.getSource().getServer());
                                    return reply(ctx.getSource(), "Waves stopped, bots removed");
                                })))
                        .then(literal("mode")
                                .then(literal("auto").executes(ctx -> {
                                    BotManager.setWaveMode(true);
                                    return reply(ctx.getSource(), "Waves: automatic");
                                }))
                                .then(literal("manual").executes(ctx -> {
                                    BotManager.setWaveMode(false);
                                    return reply(ctx.getSource(), "Waves: manual");
                                })))
                        .then(literal("character")
                                .then(argument("name", StringArgumentType.word())
                                        .suggests((ctx, builder) -> {
                                            for (UnstableKits.UnstableCharacter c : UnstableKits.CHARACTERS) {
                                                builder.suggest(c.id());
                                            }
                                            return builder.buildFuture();
                                        })
                                        .then(literal("on").executes(ctx -> setCharacter(ctx, true)))
                                        .then(literal("off").executes(ctx -> setCharacter(ctx, false)))))
                        .then(literal("arena").executes(ctx -> {
                            Arena.build(ctx.getSource().getServer());
                            return reply(ctx.getSource(), "Arena rebuilt");
                        }))
                        .then(literal("killall").executes(ctx -> {
                            BotManager.killAll(ctx.getSource().getServer());
                            return reply(ctx.getSource(), "All bots removed");
                        }))
                        .then(literal("list").executes(ctx -> {
                            StringBuilder sb = new StringBuilder("Enabled: ");
                            for (UnstableKits.UnstableCharacter c : UnstableKits.enabled(BotManager.disabledCharacters)) {
                                sb.append(c.id()).append(' ');
                            }
                            return reply(ctx.getSource(), sb.toString().trim());
                        }))));
    }

    private static int setCharacter(CommandContext<ServerCommandSource> ctx, boolean on) {
        String name = StringArgumentType.getString(ctx, "name");
        UnstableKits.UnstableCharacter c = UnstableKits.find(name);
        if (c == null) return reply(ctx.getSource(), "Unknown character: " + name);
        if (on) BotManager.disabledCharacters.remove(c.id());
        else BotManager.disabledCharacters.add(c.id());
        return reply(ctx.getSource(), c.id() + (on ? " on" : " off"));
    }

    private static int reply(ServerCommandSource source, String message) {
        source.sendFeedback(() -> Text.literal(message), false);
        return 1;
    }

    private static void playDeathSound(ServerPlayerEntity player) {
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(),
                DEATH_SOUND, SoundCategory.PLAYERS, 1.0f, 1.0f);
    }
}
