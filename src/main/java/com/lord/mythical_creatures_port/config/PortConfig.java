package com.lord.mythical_creatures_port.config;

import com.lord.mythical_creatures_port.entity.LegacyCreature.Kind;
import java.io.File;
import java.util.EnumMap;
import net.minecraftforge.common.config.Configuration;

public final class PortConfig {
    public static boolean naturalSpawns = true;
    public static boolean originalSpawnRestrictions = true;
    public static boolean reinforcements = true;
    public static boolean originalDefenses = true;
    public static boolean bossAreaAttacks = true;
    public static boolean bossBars = true;
    public static boolean originalTargeting = true;
    public static boolean originalAbilities = true;
    public static boolean literalTwilightFireball = true;
    public static boolean ponyVoices = true;
    public static boolean manticoreRoar = true;
    public static boolean creatureParticles = true;
    public static boolean bossBlockBreaking = false;
    public static boolean aquaticMovement = true;
    public static int maxBossBlocksPerPass = 24;
    public static boolean overworldOres = true;
    public static boolean netherOres = true;
    public static boolean endOres = true;
    public static int maxGroupSize = 45;
    private static final EnumMap<Kind, Integer> WEIGHTS = new EnumMap<>(Kind.class);
    private PortConfig() {}

    public static void load(File file) {
        Configuration config = new Configuration(file);
        config.load();
        naturalSpawns = config.getBoolean("naturalSpawns", "spawning", true, "Enable original biome spawn entries; restart required.");
        originalSpawnRestrictions = config.getBoolean("originalSpawnRestrictions", "spawning", true, "Apply original height, day/night, rarity and nearby same-species restrictions where supported.");
        maxGroupSize = config.getInt("maxGroupSize", "spawning", 45, 1, 64, "Maximum configured size of a natural spawn group.");
        originalDefenses = config.getBoolean("originalDefenses", "combat", true, "Enable original creature damage caps, hit delays and environmental immunities; restart required.");
        originalAbilities = config.getBoolean("originalAbilities", "combat", true, "Enable species-specific charges, area attacks and movement changes adapted from MythicalC.");
        literalTwilightFireball = config.getBoolean("literalTwilightFireball", "combat", true, "Use the original setTwi flag behavior (250 damage and 10 seconds of fire); false restores the earlier port's intended 2750 damage.");
        originalTargeting = config.getBoolean("originalTargeting", "combat", true, "Restore species-specific natural target selection for all registered creatures.");
        ponyVoices = config.getBoolean("ponyVoices", "sounds", true, "Enable ambient AppleJack and Rainbow Dash voices.");
        manticoreRoar = config.getBoolean("manticoreRoar", "sounds", true, "Enable the original Manticore ambient roar.");
        creatureParticles = config.getBoolean("creatureParticles", "interface", true, "Enable additional original-style creature particles.");
        bossBars = config.getBoolean("bossBars", "interface", true, "Show server-controlled boss health bars for major hostile creatures; restart required.");
        bossAreaAttacks = config.getBoolean("bossAreaAttacks", "combat", true, "Enable original-style boss shockwaves and area attacks.");
        bossBlockBreaking = config.getBoolean("bossBlockBreaking", "combat", false, "Optional terrain clearing for giant bosses. Respects mobGriefing; not active in original decompiled scan loops.");
        maxBossBlocksPerPass = config.getInt("maxBossBlocksPerPass", "combat", 24, 1, 128, "Maximum blocks removed by one boss per terrain-clearing pass.");
        aquaticMovement = config.getBoolean("aquaticMovement", "combat", true, "Enable Leviathan swimming and Crabzilla water seeking.");
        reinforcements = config.getBoolean("reinforcements", "combat", true, "Allow bosses and other creatures to summon reinforcements.");
        overworldOres = config.getBoolean("overworldOres", "worldgen", true, "Generate original Overworld ores in new chunks.");
        netherOres = config.getBoolean("netherOres", "worldgen", true, "Generate original Nether ores in new chunks.");
        endOres = config.getBoolean("endOres", "worldgen", true, "Generate original End ores in new chunks.");
        for (Kind kind : Kind.values()) {
            WEIGHTS.put(kind, config.getInt(kind.id, "spawn_weights", 100, 0, 1000, "Percentage of original natural spawn weight; 0 disables natural spawning. Does not add spawn rules for creatures without original entries."));
        }
        if (config.hasChanged()) config.save();
    }

    public static int spawnWeight(Kind kind) { return WEIGHTS.getOrDefault(kind, 100); }
}
