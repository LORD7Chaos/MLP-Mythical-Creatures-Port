package com.lord.mythical_creatures_port.entity;

import com.lord.mythical_creatures_port.config.PortConfig;
import com.lord.mythical_creatures_port.init.Content;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundEvent;
import java.util.Random;

final class CreatureSounds {
    private CreatureSounds() {}

    static SoundEvent ambient(LegacyCreature mob, Random random) {
        switch (mob.kind()) {
            case BEAR: return random.nextInt(3) == 0 ? SoundEvents.ENTITY_ENDERDRAGON_GROWL : null;
            case CENTIPEDE: return SoundEvents.ENTITY_SILVERFISH_AMBIENT;
            case URSA_MAJOR: return Content.SOUNDS.get("ursaroar");
            case KING_BOWSER: return Content.SOUNDS.get("beastroar");
            case APPLEJACK: return PortConfig.ponyVoices ? Content.SOUNDS.get("aj_a") : null;
            case RAINBOW_DASH: return PortConfig.ponyVoices ? Content.SOUNDS.get("dash_a") : null;
            case COCKATRICE: return Content.SOUNDS.get("cragadile_a");
            case MANTICORE: return PortConfig.manticoreRoar ? Content.SOUNDS.get("cragadile_a") : null;
            case WINDIGO: return Content.SOUNDS.get("windigo_a");
            case LEVIATHAN: case HYDRA: return SoundEvents.ENTITY_ENDERDRAGON_GROWL;
            case SPIKEZILLA: return Content.SOUNDS.get("bosshurt");
            case TOUGH_GUY: return SoundEvents.ENTITY_IRONGOLEM_STEP;
            case PHOENIX: return !mob.isPet() && !mob.isBeingRidden() && mob.getAttackTarget() == null ? SoundEvents.ENTITY_CHICKEN_AMBIENT : null;
            default: return null;
        }
    }

    static SoundEvent hurt(LegacyCreature.Kind kind) {
        switch (kind) {
            case IRON_WILL: case BEAR: case COCKATRICE: case MANTICORE: return Content.SOUNDS.get("beastroar");
            case TOUGH_GUY: return Content.SOUNDS.get("toughpain");
            case SKULL: return SoundEvents.ENTITY_SKELETON_DEATH;
            case DASH_CLOUD: return SoundEvents.ENTITY_GENERIC_EXPLODE;
            case DARKNESS: case TWILICORN_MAGIC: case SKULL_BOSS: return null;
            case RHINOCEROS: return Content.SOUNDS.get("growl");
            case TIMBER_WOLF: return SoundEvents.BLOCK_WOOD_BREAK;
            case CENTIPEDE: return SoundEvents.ENTITY_SILVERFISH_HURT;
            case DEMON_SPIDER: return SoundEvents.ENTITY_BLAZE_HURT;
            case ARCTIC_SCORPION: case CRAGADILE: case RAINBOW_CENTIPEDE: case WINDIGO: case ROBOT_SOMBRA: return SoundEvents.ENTITY_IRONGOLEM_HURT;
            case SPIKEZILLA: return SoundEvents.ENTITY_ENDERDRAGON_GROWL;
            case LEVIATHAN: return SoundEvents.ENTITY_ENDERDRAGON_HURT;
            case FLAME_DRAGON: case CRABZILLA: case HYDRA: return Content.SOUNDS.get("bosshurt");
            case PHOENIX: return SoundEvents.ENTITY_CHICKEN_HURT;
            case URSA_MAJOR: return SoundEvents.BLOCK_ANVIL_LAND;
            case KING_BOWSER: return SoundEvents.ENTITY_WITHER_HURT;
            case MAVIS: return SoundEvents.ENTITY_BAT_HURT;
            case PARASPRITE: case APPLEJACK: case RAINBOW_DASH: case TWILIGHT_SPARKLE: return SoundEvents.ENTITY_PLAYER_HURT;
            default: return SoundEvents.ENTITY_COW_HURT;
        }
    }

    static SoundEvent death(LegacyCreature.Kind kind) {
        switch (kind) {
            case TOUGH_GUY: return Content.SOUNDS.get("toughdeath");
            case URSA_MAJOR: return Content.SOUNDS.get("ursaroar");
            case RAINBOW_DASH: return Content.SOUNDS.get("rainboom");
            case WINDIGO: return Content.SOUNDS.get("lightningdeath");
            case SPIKEZILLA: return Content.SOUNDS.get("fanfare");
            case HYDRA: return SoundEvents.ENTITY_ENDERDRAGON_DEATH;
            case MAVIS: return SoundEvents.ENTITY_BAT_DEATH;
            case SKULL_BOSS: return SoundEvents.ENTITY_GENERIC_EXPLODE;
            case CENTIPEDE: return SoundEvents.ENTITY_SILVERFISH_DEATH;
            case DEMON_SPIDER: return SoundEvents.ENTITY_BLAZE_DEATH;
            default: return hurt(kind);
        }
    }
}
