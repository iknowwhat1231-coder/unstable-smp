package com.unstable;

import net.minecraft.server.MinecraftServer;

/**
 * Builds an approximation of the Unstable SMP arena on a superflat world.
 * This is NOT a copy of the original map. Change the numbers below to reshape it.
 *
 * Superflat default: grass top is at y = -61, so the floor is placed at y = -61
 * and players stand at y = -60.
 */
public final class Arena {

    public static final int HALF = 25;        // arena is (2*HALF+1) blocks square
    public static final int FLOOR_Y = -61;
    public static final int STAND_Y = -60;
    public static final int WALL_TOP_Y = -52;

    private Arena() {}

    public static void build(MinecraftServer server) {
        int h = HALF;
        int wall = WALL_TOP_Y;
        // Clear the space above the floor, then lay the floor and four walls.
        BotManager.run(server, String.format("fill %d %d %d %d %d %d air", -h, STAND_Y, -h, h, wall, h));
        BotManager.run(server, String.format("fill %d %d %d %d %d %d minecraft:smooth_stone", -h, FLOOR_Y, -h, h, FLOOR_Y, h));
        BotManager.run(server, String.format("fill %d %d %d %d %d %d minecraft:stone_bricks", -h, STAND_Y, -h, -h, wall, h));
        BotManager.run(server, String.format("fill %d %d %d %d %d %d minecraft:stone_bricks", h, STAND_Y, -h, h, wall, h));
        BotManager.run(server, String.format("fill %d %d %d %d %d %d minecraft:stone_bricks", -h + 1, STAND_Y, -h, h - 1, wall, -h));
        BotManager.run(server, String.format("fill %d %d %d %d %d %d minecraft:stone_bricks", -h + 1, STAND_Y, h, h - 1, wall, h));
        // Centre pillar so fights have cover.
        BotManager.run(server, String.format("fill -1 %d -1 1 %d 1 minecraft:obsidian", STAND_Y, STAND_Y + 3));
    }
}
