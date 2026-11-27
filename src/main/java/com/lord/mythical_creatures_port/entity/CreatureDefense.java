package com.lord.mythical_creatures_port.entity;

import com.lord.mythical_creatures_port.entity.LegacyCreature.Kind;

final class CreatureDefense {
    private CreatureDefense() {}

    static float cap(Kind kind, float damage) {
        switch (kind) {
            case HYDRA: case URSA_MAJOR: case CRABZILLA:
            case RAINBOW_DASH: case TWILIGHT_SPARKLE: return Math.min(damage, 1750F);
            case WINDIGO: case SPIKEZILLA: return Math.min(damage, 2000F);
            default: return damage;
        }
    }

    static int delay(Kind kind) {
        switch (kind) {
            case BUFFALO: case URSA_MAJOR: return 1;
            case APPLEJACK: case PHOENIX: case SKULL: case KING_BOWSER: return 5;
            case RAINBOW_DASH: return 8;
            case TIMBER_WOLF: case THUNDER_HOOVES: case MAVIS: return 10;
            case SKULL_BOSS: case YAK_PRINCE: return 15;
            case RHINOCEROS: return 16;
            case CENTIPEDE: case MANTICORE: case WINDIGO: return 20;
            case ARCTIC_SCORPION: case IRON_WILL: case CRAGADILE: return 22;
            case COCKATRICE: case CRABZILLA: case FLAME_DRAGON:
            case HYDRA: case RAINBOW_CENTIPEDE: case SPIKEZILLA: return 25;
            default: return 0;
        }
    }

    static boolean fireImmune(Kind kind) {
        switch (kind) {
            case APPLEJACK: case ARCTIC_SCORPION: case CRABZILLA: case CRAGADILE:
            case RAINBOW_DASH: case DASH_CLOUD: case FLAME_DRAGON: case KING_BOWSER:
            case LEVIATHAN: case HYDRA: case MANTICORE: case MAVIS: case PHOENIX:
            case RAINBOW_CENTIPEDE: case SKULL: case SKULL_BOSS: case SPIKEZILLA:
            case TIMBER_WOLF: case TWILIGHT_SPARKLE: case URSA_MAJOR: case WINDIGO: return true;
            default: return false;
        }
    }

    static boolean fallImmune(Kind kind) {
        switch (kind) {
            case CENTIPEDE: case IRON_WILL: case COCKATRICE: case RAINBOW_DASH:
            case DASH_CLOUD: case FLAME_DRAGON: case LEVIATHAN: case HYDRA:
            case PARASPRITE: case PHOENIX: case SKULL: case SKULL_BOSS:
            case SPIKEZILLA: case TWILIGHT_SPARKLE: case TWILICORN_MAGIC:
            case URSA_MAJOR: case WINDIGO: return true;
            default: return false;
        }
    }

    static boolean immune(Kind kind, String source) {
        if ("fall".equals(source)) return fallImmune(kind);
        if ("inWall".equals(source)) {
            switch (kind) {
                case COCKATRICE: case RAINBOW_DASH: case FLAME_DRAGON:
                case PHOENIX: case TWILIGHT_SPARKLE: case WINDIGO: return true;
                default: return false;
            }
        }
        if ("cactus".equals(source)) {
            switch (kind) {
                case APPLEJACK: case ARCTIC_SCORPION: case BEAR: case CENTIPEDE:
                case CRABZILLA: case CRAGADILE: case DARKNESS: case IRON_WILL:
                case KING_BOWSER: case BUFFALO: case HYDRA: case MANTICORE:
                case MAVIS: case MOOSE: case MOOSE_BIG: case RAINBOW_CENTIPEDE:
                case RHINOCEROS: case SKULL: case SKULL_BOSS: case SPIKEZILLA:
                case THUNDER_HOOVES: case TIMBER_WOLF: case TWILIGHT_SPARKLE:
                case URSA_MAJOR: case WINDIGO: case YAK_PRINCE: return true;
                default: return false;
            }
        }
        return false;
    }

    static boolean sameSpeciesImmune(Kind kind) {
        switch (kind) {
            case PHOENIX: case FLAME_DRAGON: case CRABZILLA: case MAVIS: case SKULL: return true;
            default: return false;
        }
    }
}
