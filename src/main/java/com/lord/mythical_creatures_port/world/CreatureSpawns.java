package com.lord.mythical_creatures_port.world;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import com.lord.mythical_creatures_port.config.PortConfig;
import com.lord.mythical_creatures_port.entity.LegacyCreature;
import com.lord.mythical_creatures_port.entity.LegacyCreature.Kind;
import java.util.EnumMap;
import java.util.EnumSet;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving.SpawnPlacementType;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.common.registry.EntityRegistry;

public final class CreatureSpawns {
    private static final EnumMap<Kind, EnumSet<EnumCreatureType>> TYPES = new EnumMap<>(Kind.class);
    private CreatureSpawns() {}

    public static void register() {
        if (!PortConfig.naturalSpawns) return;
        EntitySpawnPlacementRegistry.setPlacementType(LegacyCreature.Leviathan.class, SpawnPlacementType.IN_WATER);

        try {
            SpawnPlacementType mixed = EnumHelper.addSpawnPlacementType("MYTHICAL_CREATURES_AMPHIBIOUS", (world, pos) -> {
                Material here = world.getBlockState(pos).getMaterial();
                Material below = world.getBlockState(pos.down()).getMaterial();
                if (here == Material.WATER && below == Material.WATER) return true;
                return !here.isLiquid() && !here.isSolid() && !world.getBlockState(pos.up()).getMaterial().isSolid()
                    && world.getBlockState(pos.down()).isSideSolid(world, pos.down(), EnumFacing.UP);
            });
            if (mixed != null) {
                EntitySpawnPlacementRegistry.setPlacementType(LegacyCreature.Cragadile.class, mixed);
                EntitySpawnPlacementRegistry.setPlacementType(LegacyCreature.Crabzilla.class, mixed);
                EntitySpawnPlacementRegistry.setPlacementType(LegacyCreature.DashCloud.class, mixed);
            }
        } catch (RuntimeException | LinkageError ex) {
            MythicalCreaturesPort.LOGGER.warn("Amphibious spawn placement unavailable; mixed creatures use land placement.", ex);
        }
        add(Kind.THUNDER_HOOVES, LegacyCreature.ThunderHooves.class, 1, 1, 1, EnumCreatureType.AMBIENT, 4);
        add(Kind.THUNDER_HOOVES, LegacyCreature.ThunderHooves.class, 2, 1, 1, EnumCreatureType.AMBIENT, 2);
        add(Kind.BUFFALO, LegacyCreature.Buffalo.class, 5, 2, 4, EnumCreatureType.MONSTER, 2);
        add(Kind.BUFFALO, LegacyCreature.Buffalo.class, 5, 2, 3, EnumCreatureType.MONSTER, 35);
        add(Kind.BUFFALO, LegacyCreature.Buffalo.class, 5, 2, 3, EnumCreatureType.MONSTER, 36);
        add(Kind.BUFFALO, LegacyCreature.Buffalo.class, 5, 2, 4, EnumCreatureType.AMBIENT, 2);
        add(Kind.BUFFALO, LegacyCreature.Buffalo.class, 5, 2, 3, EnumCreatureType.AMBIENT, 35);
        add(Kind.BUFFALO, LegacyCreature.Buffalo.class, 5, 2, 3, EnumCreatureType.AMBIENT, 36);
        add(Kind.CRAGADILE, LegacyCreature.Cragadile.class, 1, 1, 1, EnumCreatureType.WATER_CREATURE, 7);
        add(Kind.CRAGADILE, LegacyCreature.Cragadile.class, 1, 1, 2, EnumCreatureType.WATER_CREATURE, 6);
        add(Kind.CRAGADILE, LegacyCreature.Cragadile.class, 1, 1, 1, EnumCreatureType.AMBIENT, 6);
        add(Kind.WINDIGO, LegacyCreature.Windigo.class, 1, 1, 1, EnumCreatureType.AMBIENT, 13);
        add(Kind.WINDIGO, LegacyCreature.Windigo.class, 1, 1, 1, EnumCreatureType.AMBIENT, 34);
        add(Kind.HYDRA, LegacyCreature.Hydra.class, 1, 1, 1, EnumCreatureType.CREATURE, 6);
        add(Kind.HYDRA, LegacyCreature.Hydra.class, 1, 1, 1, EnumCreatureType.CREATURE, 25);
        add(Kind.HYDRA, LegacyCreature.Hydra.class, 1, 1, 1, EnumCreatureType.MONSTER, 8);
        add(Kind.FLAME_DRAGON, LegacyCreature.FlameDragon.class, 1, 1, 1, EnumCreatureType.MONSTER, 8);
        add(Kind.DEMON_SPIDER, LegacyCreature.DemonSpider.class, 3, 1, 6, EnumCreatureType.AMBIENT, 21);
        add(Kind.DEMON_SPIDER, LegacyCreature.DemonSpider.class, 3, 1, 6, EnumCreatureType.AMBIENT, 22);
        add(Kind.DEMON_SPIDER, LegacyCreature.DemonSpider.class, 2, 1, 1, EnumCreatureType.AMBIENT, 4);
        add(Kind.RAINBOW_CENTIPEDE, LegacyCreature.RainbowCentipede.class, 4, 1, 4, EnumCreatureType.MONSTER, 21);
        add(Kind.RAINBOW_CENTIPEDE, LegacyCreature.RainbowCentipede.class, 4, 1, 4, EnumCreatureType.MONSTER, 22);
        add(Kind.CENTIPEDE, LegacyCreature.Centipede.class, 14, 5, 12, EnumCreatureType.AMBIENT, 21);
        add(Kind.CENTIPEDE, LegacyCreature.Centipede.class, 14, 5, 12, EnumCreatureType.AMBIENT, 22);
        add(Kind.CENTIPEDE, LegacyCreature.Centipede.class, 4, 4, 6, EnumCreatureType.AMBIENT, 4);
        add(Kind.CENTIPEDE, LegacyCreature.Centipede.class, 14, 3, 12, EnumCreatureType.AMBIENT, 23);
        add(Kind.CENTIPEDE, LegacyCreature.Centipede.class, 4, 4, 6, EnumCreatureType.AMBIENT, 27);
        add(Kind.ARCTIC_SCORPION, LegacyCreature.ArcticScorpion.class, 1, 1, 1, EnumCreatureType.AMBIENT, 13);
        add(Kind.ARCTIC_SCORPION, LegacyCreature.ArcticScorpion.class, 1, 1, 1, EnumCreatureType.AMBIENT, 12);
        add(Kind.ARCTIC_SCORPION, LegacyCreature.ArcticScorpion.class, 1, 1, 1, EnumCreatureType.AMBIENT, 10);
        add(Kind.ARCTIC_SCORPION, LegacyCreature.ArcticScorpion.class, 1, 1, 1, EnumCreatureType.AMBIENT, 11);
        add(Kind.ARCTIC_SCORPION, LegacyCreature.ArcticScorpion.class, 1, 1, 1, EnumCreatureType.AMBIENT, 34);
        add(Kind.BEAR, LegacyCreature.Bear.class, 10, 2, 20, EnumCreatureType.AMBIENT, 4);
        add(Kind.BEAR, LegacyCreature.Bear.class, 10, 2, 15, EnumCreatureType.AMBIENT, 27);
        add(Kind.BEAR, LegacyCreature.Bear.class, 15, 4, 25, EnumCreatureType.AMBIENT, 29);
        add(Kind.BEAR, LegacyCreature.Bear.class, 10, 2, 15, EnumCreatureType.AMBIENT, 5);
        add(Kind.BEAR, LegacyCreature.Bear.class, 15, 2, 15, EnumCreatureType.AMBIENT, 18);
        add(Kind.BEAR, LegacyCreature.Bear.class, 2, 1, 1, EnumCreatureType.MONSTER, 9);
        add(Kind.PHOENIX, LegacyCreature.Phoenix.class, 2, 1, 5, EnumCreatureType.AMBIENT, 3);
        add(Kind.PHOENIX, LegacyCreature.Phoenix.class, 2, 1, 5, EnumCreatureType.AMBIENT, 20);
        add(Kind.PHOENIX, LegacyCreature.Phoenix.class, 2, 1, 6, EnumCreatureType.AMBIENT, 37);
        add(Kind.PHOENIX, LegacyCreature.Phoenix.class, 2, 2, 5, EnumCreatureType.AMBIENT, 39);
        add(Kind.PHOENIX, LegacyCreature.Phoenix.class, 3, 2, 5, EnumCreatureType.AMBIENT, 38);
        add(Kind.RAINBOW_DASH, LegacyCreature.RainbowDash.class, 1, 1, 1, EnumCreatureType.AMBIENT, 4);
        add(Kind.RAINBOW_DASH, LegacyCreature.RainbowDash.class, 1, 1, 1, EnumCreatureType.AMBIENT, 1);
        add(Kind.RAINBOW_DASH, LegacyCreature.RainbowDash.class, 2, 1, 1, EnumCreatureType.AMBIENT, 16);
        add(Kind.RAINBOW_DASH, LegacyCreature.RainbowDash.class, 1, 1, 1, EnumCreatureType.AMBIENT, 27);
        add(Kind.APPLEJACK, LegacyCreature.AppleJack.class, 1, 1, 1, EnumCreatureType.AMBIENT, 4);
        add(Kind.APPLEJACK, LegacyCreature.AppleJack.class, 2, 1, 1, EnumCreatureType.AMBIENT, 1);
        add(Kind.APPLEJACK, LegacyCreature.AppleJack.class, 1, 1, 1, EnumCreatureType.AMBIENT, 16);
        add(Kind.APPLEJACK, LegacyCreature.AppleJack.class, 1, 1, 1, EnumCreatureType.AMBIENT, 27);
        add(Kind.MOOSE, LegacyCreature.Moose.class, 40, 1, 6, EnumCreatureType.AMBIENT, 4);
        add(Kind.MOOSE, LegacyCreature.Moose.class, 40, 1, 6, EnumCreatureType.AMBIENT, 5);
        add(Kind.MOOSE, LegacyCreature.Moose.class, 40, 1, 6, EnumCreatureType.AMBIENT, 27);
        add(Kind.MOOSE, LegacyCreature.Moose.class, 40, 1, 6, EnumCreatureType.AMBIENT, 19);
        add(Kind.MOOSE_BIG, LegacyCreature.MooseBig.class, 30, 1, 5, EnumCreatureType.AMBIENT, 4);
        add(Kind.MOOSE_BIG, LegacyCreature.MooseBig.class, 30, 1, 5, EnumCreatureType.AMBIENT, 5);
        add(Kind.MOOSE_BIG, LegacyCreature.MooseBig.class, 30, 1, 5, EnumCreatureType.AMBIENT, 19);
        add(Kind.MOOSE_BIG, LegacyCreature.MooseBig.class, 30, 1, 5, EnumCreatureType.AMBIENT, 32);
        add(Kind.MOOSE_BIG, LegacyCreature.MooseBig.class, 30, 1, 5, EnumCreatureType.AMBIENT, 33);
        add(Kind.MOOSE_BIG, LegacyCreature.MooseBig.class, 30, 1, 5, EnumCreatureType.AMBIENT, 13);
        add(Kind.MOOSE_BIG, LegacyCreature.MooseBig.class, 30, 1, 5, EnumCreatureType.AMBIENT, 18);
        add(Kind.MOOSE_BIG, LegacyCreature.MooseBig.class, 30, 1, 5, EnumCreatureType.AMBIENT, 34);
        add(Kind.KING_BOWSER, LegacyCreature.KingBowser.class, 2, 1, 1, EnumCreatureType.AMBIENT, 8);
        add(Kind.LEVIATHAN, LegacyCreature.Leviathan.class, 5, 1, 15, EnumCreatureType.WATER_CREATURE, 0);
        add(Kind.LEVIATHAN, LegacyCreature.Leviathan.class, 8, 2, 20, EnumCreatureType.WATER_CREATURE, 24);
        add(Kind.TOUGH_GUY, LegacyCreature.ToughGuy.class, 8, 2, 4, EnumCreatureType.AMBIENT, 1);
        add(Kind.TOUGH_GUY, LegacyCreature.ToughGuy.class, 6, 1, 2, EnumCreatureType.AMBIENT, 4);
        add(Kind.TOUGH_GUY, LegacyCreature.ToughGuy.class, 6, 1, 2, EnumCreatureType.AMBIENT, 18);
        add(Kind.TOUGH_GUY, LegacyCreature.ToughGuy.class, 6, 1, 2, EnumCreatureType.AMBIENT, 27);
        add(Kind.TOUGH_GUY, LegacyCreature.ToughGuy.class, 6, 1, 2, EnumCreatureType.AMBIENT, 28);
        add(Kind.MANTICORE, LegacyCreature.Manticore.class, 2, 1, 1, EnumCreatureType.AMBIENT, 4);
        add(Kind.MANTICORE, LegacyCreature.Manticore.class, 4, 1, 1, EnumCreatureType.AMBIENT, 21);
        add(Kind.MANTICORE, LegacyCreature.Manticore.class, 5, 1, 2, EnumCreatureType.AMBIENT, 22);
        add(Kind.ROBOT_SOMBRA, LegacyCreature.RobotSombra.class, 2, 1, 6, EnumCreatureType.AMBIENT, 9);
        add(Kind.ROBOT_SOMBRA, LegacyCreature.RobotSombra.class, 3, 1, 6, EnumCreatureType.AMBIENT, 14);
        add(Kind.ROBOT_SOMBRA, LegacyCreature.RobotSombra.class, 3, 1, 6, EnumCreatureType.AMBIENT, 15);
        add(Kind.ROBOT_SOMBRA, LegacyCreature.RobotSombra.class, 5, 1, 6, EnumCreatureType.AMBIENT, 1);
        add(Kind.ROBOT_SOMBRA, LegacyCreature.RobotSombra.class, 4, 1, 6, EnumCreatureType.AMBIENT, 25);
        add(Kind.ROBOT_SOMBRA, LegacyCreature.RobotSombra.class, 1, 1, 6, EnumCreatureType.AMBIENT, 37);
        add(Kind.TIMBER_WOLF, LegacyCreature.TimberWolf.class, 20, 1, 3, EnumCreatureType.AMBIENT, 4);
        add(Kind.TIMBER_WOLF, LegacyCreature.TimberWolf.class, 20, 1, 3, EnumCreatureType.AMBIENT, 18);
        add(Kind.TIMBER_WOLF, LegacyCreature.TimberWolf.class, 20, 1, 3, EnumCreatureType.AMBIENT, 27);
        add(Kind.TIMBER_WOLF, LegacyCreature.TimberWolf.class, 20, 1, 3, EnumCreatureType.AMBIENT, 28);
        add(Kind.COCKATRICE, LegacyCreature.Cockatrice.class, 4, 1, 1, EnumCreatureType.AMBIENT, 18);
        add(Kind.COCKATRICE, LegacyCreature.Cockatrice.class, 4, 1, 1, EnumCreatureType.AMBIENT, 21);
        add(Kind.COCKATRICE, LegacyCreature.Cockatrice.class, 4, 1, 1, EnumCreatureType.AMBIENT, 22);
        add(Kind.COCKATRICE, LegacyCreature.Cockatrice.class, 4, 1, 1, EnumCreatureType.AMBIENT, 4);
        add(Kind.COCKATRICE, LegacyCreature.Cockatrice.class, 5, 2, 2, EnumCreatureType.AMBIENT, 27);
        add(Kind.COCKATRICE, LegacyCreature.Cockatrice.class, 5, 1, 1, EnumCreatureType.AMBIENT, 28);
        add(Kind.TIMBER_WOLF, LegacyCreature.TimberWolf.class, 20, 1, 4, EnumCreatureType.AMBIENT, 5);
        add(Kind.TIMBER_WOLF, LegacyCreature.TimberWolf.class, 20, 1, 3, EnumCreatureType.AMBIENT, 19);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 40, 4, 40, EnumCreatureType.CREATURE, 4);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 40, 4, 40, EnumCreatureType.CREATURE, 29);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 40, 4, 40, EnumCreatureType.CREATURE, 18);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 40, 4, 40, EnumCreatureType.CREATURE, 27);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 40, 4, 40, EnumCreatureType.CREATURE, 28);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 30, 3, 30, EnumCreatureType.CREATURE, 35);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 20, 2, 20, EnumCreatureType.CREATURE, 36);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 30, 1, 36, EnumCreatureType.CREATURE, 1);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 20, 1, 32, EnumCreatureType.CREATURE, 5);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 20, 1, 32, EnumCreatureType.CREATURE, 19);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 50, 4, 45, EnumCreatureType.CREATURE, 21);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 50, 4, 45, EnumCreatureType.CREATURE, 22);
        add(Kind.PARASPRITE, LegacyCreature.Parasprite.class, 45, 4, 36, EnumCreatureType.CREATURE, 6);
        add(Kind.CRABZILLA, LegacyCreature.Crabzilla.class, 1, 1, 1, EnumCreatureType.WATER_CREATURE, 0);
        add(Kind.CRABZILLA, LegacyCreature.Crabzilla.class, 1, 1, 1, EnumCreatureType.CREATURE, 16);
        add(Kind.CRABZILLA, LegacyCreature.Crabzilla.class, 1, 1, 1, EnumCreatureType.CREATURE, 26);
        add(Kind.DASH_CLOUD, LegacyCreature.DashCloud.class, 6, 1, 2, EnumCreatureType.WATER_CREATURE, 0);
        add(Kind.DASH_CLOUD, LegacyCreature.DashCloud.class, 4, 1, 1, EnumCreatureType.CREATURE, 16);
        add(Kind.IRON_WILL, LegacyCreature.IronWill.class, 1, 1, 1, EnumCreatureType.AMBIENT, 4);
        add(Kind.IRON_WILL, LegacyCreature.IronWill.class, 1, 1, 1, EnumCreatureType.AMBIENT, 3);
        add(Kind.IRON_WILL, LegacyCreature.IronWill.class, 1, 1, 1, EnumCreatureType.AMBIENT, 20);
        add(Kind.IRON_WILL, LegacyCreature.IronWill.class, 1, 1, 1, EnumCreatureType.AMBIENT, 14);
        add(Kind.IRON_WILL, LegacyCreature.IronWill.class, 1, 1, 1, EnumCreatureType.AMBIENT, 15);
        add(Kind.CRABZILLA, LegacyCreature.Crabzilla.class, 1, 1, 1, EnumCreatureType.CREATURE, 14);
        add(Kind.CRABZILLA, LegacyCreature.Crabzilla.class, 1, 1, 1, EnumCreatureType.CREATURE, 15);
        add(Kind.SKULL, LegacyCreature.Skull.class, 5, 1, 2, EnumCreatureType.AMBIENT, 8);
        add(Kind.SKULL, LegacyCreature.Skull.class, 5, 1, 2, EnumCreatureType.AMBIENT, 25);
        add(Kind.SKULL_BOSS, LegacyCreature.SkullBoss.class, 1, 1, 1, EnumCreatureType.AMBIENT, 8);
        add(Kind.SKULL_BOSS, LegacyCreature.SkullBoss.class, 1, 1, 1, EnumCreatureType.AMBIENT, 25);
        add(Kind.YAK_PRINCE, LegacyCreature.YakPrince.class, 1, 1, 1, EnumCreatureType.CREATURE, 31);
        add(Kind.SPIKEZILLA, LegacyCreature.Spikezilla.class, 1, 1, 1, EnumCreatureType.AMBIENT, 1);
        add(Kind.SPIKEZILLA, LegacyCreature.Spikezilla.class, 1, 1, 1, EnumCreatureType.AMBIENT, 12);
        add(Kind.SPIKEZILLA, LegacyCreature.Spikezilla.class, 1, 1, 1, EnumCreatureType.AMBIENT, 30);
        add(Kind.SPIKEZILLA, LegacyCreature.Spikezilla.class, 1, 1, 1, EnumCreatureType.AMBIENT, 31);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 10, 1, 2, EnumCreatureType.CREATURE, 35);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 5, 1, 2, EnumCreatureType.CREATURE, 36);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 6, 1, 2, EnumCreatureType.CREATURE, 37);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 5, 1, 1, EnumCreatureType.CREATURE, 38);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 4, 1, 1, EnumCreatureType.CREATURE, 39);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 10, 1, 1, EnumCreatureType.AMBIENT, 35);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 5, 1, 2, EnumCreatureType.AMBIENT, 36);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 6, 1, 2, EnumCreatureType.AMBIENT, 37);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 5, 1, 1, EnumCreatureType.AMBIENT, 38);
        add(Kind.RHINOCEROS, LegacyCreature.Rhinoceros.class, 4, 1, 1, EnumCreatureType.AMBIENT, 39);
    }

    private static void add(Kind kind, Class<? extends LegacyCreature> type, int weight, int min, int max, EnumCreatureType category, int biomeId) {
        int percent = PortConfig.spawnWeight(kind);
        if (percent == 0) return;
        Biome biome = Biome.getBiome(biomeId);
        if (biome == null) return;
        int adjusted = Math.max(1, Math.round(weight * percent / 100F));
        int limit = PortConfig.maxGroupSize;
        EntityRegistry.addSpawn(type, adjusted, Math.min(min, limit), Math.min(max, limit), category, biome);
        TYPES.computeIfAbsent(kind, key -> EnumSet.noneOf(EnumCreatureType.class)).add(category);
    }

    public static boolean countsAs(Kind kind, EnumCreatureType category) {
        EnumSet<EnumCreatureType> types = TYPES.get(kind);
        return types != null && types.contains(category);
    }

    public static boolean aquatic(Kind kind) {
        return kind == Kind.LEVIATHAN || kind == Kind.CRAGADILE || kind == Kind.CRABZILLA || kind == Kind.DASH_CLOUD;
    }

    public static boolean canSpawn(LegacyCreature creature) {
        World world = creature.world;
        if (world.getDifficulty() == EnumDifficulty.PEACEFUL) return false;
        if (creature.kind() == Kind.LEVIATHAN && !creature.isInWater() && world.getBlockState(new BlockPos(creature)).getMaterial() != Material.WATER) return false;
        if (!PortConfig.originalSpawnRestrictions) return true;
        boolean surface = world.provider.getDimension() == 0;
        boolean day = world.isDaytime();
        switch (creature.kind()) {
            case THUNDER_HOOVES:
                if (creature.posY < 50D) return false;
                if (surface && day) return false;
                break;
            case BUFFALO:
                if (creature.posY < 50D) return false;
                break;
            case CRAGADILE:
                if (surface && day) return false;
                if (nearby(creature, 32.0D, 12.0D)) return false;
                break;
            case WINDIGO:
                if (world.rand.nextInt(10) != 1) return false;
                if (nearby(creature, 256.0D, 256.0D)) return false;
                break;
            case HYDRA:
                if (world.rand.nextInt(3) != 1) return false;
                if (creature.posY < 52D) return false;
                if (surface && day) return false;
                if (nearby(creature, 72.0D, 36.0D)) return false;
                break;
            case FLAME_DRAGON:
                if (creature.posY < 20D) return false;
                if (surface && day) return false;
                if (nearby(creature, 64.0D, 32.0D)) return false;
                break;
            case DEMON_SPIDER:
                if (nearby(creature, 24.0D, 12.0D)) return false;
                break;
            case RAINBOW_CENTIPEDE:
                if (surface && day) return false;
                if (nearby(creature, 16.0D, 6.0D)) return false;
                break;
            case CENTIPEDE:
                if (surface && day) return false;
                if (nearby(creature, 16.0D, 6.0D)) return false;
                break;
            case ARCTIC_SCORPION:
                if (surface && day) return false;
                if (nearby(creature, 64.0D, 32.0D)) return false;
                break;
            case PHOENIX:
                if (creature.posY < 70D) return false;
                if (surface && day) return false;
                if (nearby(creature, 64.0D, 32.0D)) return false;
                break;
            case RAINBOW_DASH:
                if (creature.posY < 50D) return false;
                if (surface && !day) return false;
                if (nearby(creature, 256.0D, 256.0D)) return false;
                break;
            case APPLEJACK:
                if (creature.posY < 50D) return false;
                if (surface && !day) return false;
                if (nearby(creature, 256.0D, 256.0D)) return false;
                break;
            case MOOSE:
                if (surface && day) return false;
                if (nearby(creature, 16.0D, 6.0D)) return false;
                break;
            case MOOSE_BIG:
                if (surface && day) return false;
                if (nearby(creature, 16.0D, 6.0D)) return false;
                break;
            case KING_BOWSER:
                if (surface && day) return false;
                if (nearby(creature, 128.0D, 64.0D)) return false;
                break;
            case LEVIATHAN:
                if (surface && day) return false;
                if (nearby(creature, 64.0D, 32.0D)) return false;
                break;
            case TOUGH_GUY:
                if (surface && day) return false;
                if (nearby(creature, 16.0D, 6.0D)) return false;
                break;
            case MANTICORE:
                if (surface && day) return false;
                if (nearby(creature, 16.0D, 6.0D)) return false;
                break;
            case ROBOT_SOMBRA:
                if (creature.posY < 50D) return false;
                if (surface && day) return false;
                if (nearby(creature, 16.0D, 8.0D)) return false;
                break;
            case TIMBER_WOLF:
                if (creature.posY < 50D) return false;
                if (nearby(creature, 20.0D, 6.0D)) return false;
                break;
            case COCKATRICE:
                if (creature.posY < 45D) return false;
                if (surface && day) return false;
                if (nearby(creature, 128.0D, 64.0D)) return false;
                break;
            case PARASPRITE:
                if (creature.posY < 50D) return false;
                if (surface && !day) return false;
                if (nearby(creature, 32.0D, 16.0D)) return false;
                break;
            case CRABZILLA:
                if (creature.posY < 50D) return false;
                if (surface && !day) return false;
                if (nearby(creature, 256.0D, 256.0D)) return false;
                break;
            case DASH_CLOUD:
                if (creature.posY < 70D) return false;
                if (surface && day) return false;
                if (nearby(creature, 64.0D, 32.0D)) return false;
                break;
            case SKULL:
                if (nearby(creature, 64.0D, 32.0D)) return false;
                break;
            case SKULL_BOSS:
                if (nearby(creature, 64.0D, 32.0D)) return false;
                break;
            case YAK_PRINCE:
                if (creature.posY < 50D) return false;
                if (surface && day) return false;
                break;
            case SPIKEZILLA:
                if (world.rand.nextInt(60) != 1) return false;
                if (creature.posY < 50D) return false;
                if (nearby(creature, 72.0D, 36.0D)) return false;
                break;
            case RHINOCEROS:
                if (creature.posY < 40D) return false;
                break;
            default: break;
        }
        return true;
    }

    private static boolean nearby(LegacyCreature creature, double horizontal, double vertical) {
        for (LegacyCreature other : creature.world.getEntitiesWithinAABB(LegacyCreature.class,
            creature.getEntityBoundingBox().grow(horizontal, vertical, horizontal))) {
            if (other != creature && other.isEntityAlive() && other.kind() == creature.kind()) return true;
        }
        return false;
    }
}
