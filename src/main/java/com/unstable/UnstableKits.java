package com.unstable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The Unstable characters and their kits.
 * Each kit entry is "minecraft:item" or "minecraft:item*count".
 * Edit these lists to change a kit; the bot spawner reads them directly.
 */
public final class UnstableKits {

    public record UnstableCharacter(String id, List<String> kit) {}

    /** Armor every bot wears. The chestplate is skipped for elytra users. */
    public static final List<String> ARMOR = List.of(
            "minecraft:netherite_helmet",
            "minecraft:netherite_leggings",
            "minecraft:netherite_boots"
    );
    public static final String CHESTPLATE = "minecraft:netherite_chestplate";

    public static final List<UnstableCharacter> CHARACTERS = List.of(
            new UnstableCharacter("wemmbu", List.of(
                    "minecraft:elytra", "minecraft:mace", "minecraft:firework_rocket*32")),
            new UnstableCharacter("minutech", List.of(
                    "minecraft:elytra", "minecraft:mace", "minecraft:firework_rocket*32")),
            new UnstableCharacter("Theobaldthebird", List.of(
                    "minecraft:tnt_minecart", "minecraft:rail*32", "minecraft:tnt*16", "minecraft:netherite_sword")),
            new UnstableCharacter("spoke", List.of(
                    "minecraft:tnt*16", "minecraft:flint_and_steel", "minecraft:fishing_rod")),
            new UnstableCharacter("mapicc", List.of(
                    "minecraft:netherite_sword", "minecraft:shield", "minecraft:golden_apple*8")),
            new UnstableCharacter("horace_altman", List.of(
                    "minecraft:netherite_sword", "minecraft:shield", "minecraft:golden_apple*8")),
            new UnstableCharacter("fymada", List.of(
                    "minecraft:netherite_sword", "minecraft:shield", "minecraft:golden_apple*8")),
            new UnstableCharacter("prince_zam", List.of(
                    "minecraft:netherite_sword", "minecraft:shield", "minecraft:golden_apple*8")),
            new UnstableCharacter("eggchan", List.of(
                    "minecraft:netherite_sword", "minecraft:shield", "minecraft:golden_apple*8")),
            new UnstableCharacter("parrotx2", List.of(
                    "minecraft:crossbow", "minecraft:firework_rocket*32", "minecraft:arrow*64")),
            new UnstableCharacter("jaden_man", List.of(
                    "minecraft:trident", "minecraft:water_bucket", "minecraft:mace")),
            new UnstableCharacter("flamefrags", List.of(
                    "minecraft:netherite_spear", "minecraft:mace", "minecraft:tnt*16"))
    );

    private UnstableKits() {}

    /** Characters that are switched on, in list order. */
    public static List<UnstableCharacter> enabled(Set<String> disabledIds) {
        List<UnstableCharacter> out = new ArrayList<>();
        for (UnstableCharacter c : CHARACTERS) {
            if (!disabledIds.contains(c.id())) out.add(c);
        }
        return out;
    }

    public static UnstableCharacter find(String id) {
        for (UnstableCharacter c : CHARACTERS) {
            if (c.id().equalsIgnoreCase(id)) return c;
        }
        return null;
    }

    /** Splits "minecraft:tnt*16" into {"minecraft:tnt", "16"}. */
    public static String[] parse(String entry) {
        int star = entry.indexOf('*');
        if (star < 0) return new String[] {entry, "1"};
        return new String[] {entry.substring(0, star), entry.substring(star + 1)};
    }
}
