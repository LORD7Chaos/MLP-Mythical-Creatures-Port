package com.lord.mythical_creatures_port.entity;

import net.minecraft.entity.EntityLivingBase;

final class CreatureCombat {
    private CreatureCombat() {}

    static boolean ranged(LegacyCreature.Kind k) {
        switch (k) {
            case KING_BOWSER: case HYDRA: case SPIKEZILLA: case SKULL_BOSS: case SKULL:
            case MAVIS: case TWILIGHT_SPARKLE: case RAINBOW_DASH: case WINDIGO: case FLAME_DRAGON: case APPLEJACK: return true;
            default: return false;
        }
    }

    static int burstSize(LegacyCreature.Kind k) {
        switch (k) {
            case HYDRA: case SPIKEZILLA: case TWILIGHT_SPARKLE: case MAVIS: case WINDIGO: case APPLEJACK: return 8;
            case RAINBOW_DASH: return 6;
            default: return 1;
        }
    }

    static boolean usesRandomStream(LegacyCreature.Kind k) {
        return k == LegacyCreature.Kind.APPLEJACK || k == LegacyCreature.Kind.RAINBOW_DASH || k == LegacyCreature.Kind.MAVIS || k == LegacyCreature.Kind.TWILIGHT_SPARKLE;
    }
    static int recovery(LegacyCreature.Kind k) {
        return k == LegacyCreature.Kind.KING_BOWSER ? 16 : 30;
    }

    static boolean fire(LegacyCreature mob, EntityLivingBase target, int remaining) {
        MagicShot.Kind shot;
        float speed = 1.4F;
        switch (mob.kind()) {
            case SKULL: shot = MagicShot.Kind.SKULL_FIREBALL; break;
            case KING_BOWSER: case SKULL_BOSS: shot = MagicShot.Kind.BOWSER_FIREBALL; break;
            case HYDRA: shot = remaining % 4 == 0 ? MagicShot.Kind.HYDRA_HEAVY : MagicShot.Kind.HYDRA_FIREBALL; break;
            case FLAME_DRAGON: shot = MagicShot.Kind.DRAGON_FIREBALL; break;
            case SPIKEZILLA:
                switch(remaining % 4) {
                    case 0: shot=MagicShot.Kind.PHOENIX; break;
                    case 1: shot=MagicShot.Kind.MAVIS; break;
                    case 2: shot=MagicShot.Kind.WINDIGO_POWER; break;
                    default: shot=MagicShot.Kind.FIRE; break;
                }
                speed=2.5F; break;
            case MAVIS: shot = MagicShot.Kind.MAVIS; break;
            case RAINBOW_DASH: shot = MagicShot.Kind.RAINBOW; speed = 5.4F; break;
            case TWILIGHT_SPARKLE: shot = remaining % 4 == 0 ? MagicShot.Kind.TWILIGHT_FIREBALL : MagicShot.Kind.BOSS_TWILIGHT; break;
            case APPLEJACK: shot = MagicShot.Kind.APPLE_PROJECTILE; speed = 2.4F; break;
            case WINDIGO: shot = remaining % 4 == 0 ? MagicShot.Kind.WINDIGO_MAGIC : remaining % 2 == 0 ? MagicShot.Kind.WINDIGO_HEAVY : MagicShot.Kind.WINDIGO_POWER; break;
            default: return false;
        }
        return MagicShot.fireAt(mob.world, mob, target, shot, speed);
    }

    static double range(LegacyCreature.Kind k) {
        switch (k) {
            case APPLEJACK: return 100;
            case SKULL: return 45;
            case SKULL_BOSS: return 65;
            case HYDRA: case SPIKEZILLA: case WINDIGO: return 64;
            default: return 32;
        }
    }
}
