package com.unstable;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Spawns Carpet bots (named ub0, ub1, ...), gives them their character kits,
 * tracks waves, and kills every bot when a human dies.
 */
public final class BotManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("unstable-smp");
    public static final String BOT_PREFIX = "ub";
    public static final int MIN_BOTS = 24;
    public static final int MAX_BOTS = 200;
    private static final int AUTO_WAVE_DELAY_TICKS = 100; // 5 seconds

    // Settings
    public static int botCount = MIN_BOTS;
    public static boolean autoWaves = false;
    public static final Set<String> disabledCharacters = new HashSet<>();

    // State
    public static int wave = 0;
    private static final Set<String> alive = new LinkedHashSet<>();
    private static final List<Task> tasks = new ArrayList<>();
    private static long tick = 0;
    private static final ServerBossBar waveBar =
            new ServerBossBar(Text.literal("Wave 1"), BossBar.Color.RED, BossBar.Style.PROGRESS);

    private record Task(long dueTick, Runnable action) {}

    private BotManager() {}

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tick++;
            runDueTasks();
            syncBossBar(server);
        });
    }

    private static boolean isBotName(String name) {
        return name != null && name.matches(BOT_PREFIX + "\\d+");
    }

    /** Runs a server command with full permissions. Failures are logged, not thrown. */
    public static void run(MinecraftServer server, String command) {
        try {
            server.getCommandManager().getDispatcher().execute(command, server.getCommandSource().withSilent());
        } catch (CommandSyntaxException e) {
            LOGGER.warn("Command failed: {} ({})", command, e.getMessage());
        }
    }

    /** Spawns the bots for the current settings, replacing any already alive. */
    public static String spawn(MinecraftServer server, int count) {
        List<UnstableKits.UnstableCharacter> enabled = UnstableKits.enabled(disabledCharacters);
        if (enabled.isEmpty()) {
            return "No characters are enabled. Turn one on with /unstable character <name> on";
        }
        killAll(server);
        botCount = count;

        for (int i = 0; i < count; i++) {
            UnstableKits.UnstableCharacter character = enabled.get(i % enabled.size());
            String name = BOT_PREFIX + i;
            double angle = 2 * Math.PI * i / count;
            int x = (int) Math.round(15 * Math.cos(angle));
            int z = (int) Math.round(15 * Math.sin(angle));
            run(server, String.format("player %s spawn at %d %d %d facing 0 0", name, x, Arena.STAND_Y, z));
            alive.add(name);
            scheduleKit(server, name, character);
        }
        return "Spawned " + count + " bots";
    }

    private static void scheduleKit(MinecraftServer server, String name, UnstableKits.UnstableCharacter character) {
        // Wait a few ticks so the bot exists before giving items.
        schedule(5, () -> {
            for (String entry : UnstableKits.ARMOR) {
                run(server, "give " + name + " " + entry);
            }
            boolean elytra = character.kit().stream().anyMatch(e -> e.startsWith("minecraft:elytra"));
            if (!elytra) run(server, "give " + name + " " + UnstableKits.CHESTPLATE);
            for (String entry : character.kit()) {
                String[] parts = UnstableKits.parse(entry);
                run(server, "give " + name + " " + parts[0] + " " + parts[1]);
            }
        });
    }

    /** Kills and removes every alive bot. */
    public static void killAll(MinecraftServer server) {
        for (String name : new ArrayList<>(alive)) {
            run(server, "player " + name + " kill");
            schedule(20, () -> run(server, "player " + name + " stop"));
        }
        alive.clear();
    }

    /** Called when a bot dies. In auto mode, starts wave 2 after wave 1 is cleared. */
    public static void onBotDeath(MinecraftServer server, String name) {
        if (!alive.remove(name)) return; // already cleared by killAll
        if (alive.isEmpty() && autoWaves && wave == 1) {
            schedule(AUTO_WAVE_DELAY_TICKS, () -> startWave(server, 2));
        }
    }

    /** Starts wave 1 or 2 and spawns that wave's bots. */
    public static String startWave(MinecraftServer server, int n) {
        wave = n;
        waveBar.setName(Text.literal("Wave " + n));
        return spawn(server, botCount);
    }

    public static void setWaveMode(boolean auto) {
        autoWaves = auto;
    }

    public static void stopWaves(MinecraftServer server) {
        killAll(server);
        wave = 0;
    }

    public static Set<String> aliveNames() {
        return new LinkedHashSet<>(alive);
    }

    private static void syncBossBar(MinecraftServer server) {
        if (wave == 0) {
            waveBar.clearPlayers();
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!isBotName(player.getName().getString()) && !waveBar.getPlayers().contains(player)) {
                waveBar.addPlayer(player);
            }
        }
    }

    private static void schedule(int delayTicks, Runnable action) {
        tasks.add(new Task(tick + delayTicks, action));
    }

    private static void runDueTasks() {
        List<Task> due = new ArrayList<>();
        tasks.removeIf(t -> {
            if (t.dueTick() <= tick) {
                due.add(t);
                return true;
            }
            return false;
        });
        for (Task t : due) t.action().run();
    }
}
