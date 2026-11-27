package com.lord.mythical_creatures_port.entity;

import net.minecraft.util.EnumParticleTypes;
import java.util.Random;

final class CreatureParticles {
    private CreatureParticles() {}

    static void status(LegacyCreature mob, byte id, Random random) {
        if (id == 3) {
            if (mob.kind() == LegacyCreature.Kind.WINDIGO) burst(mob,random,16,16,8,EnumParticleTypes.EXPLOSION_HUGE,EnumParticleTypes.FIREWORKS_SPARK);
            if (mob.kind() == LegacyCreature.Kind.MOOSE) burst(mob,random,6,4,3,EnumParticleTypes.EXPLOSION_HUGE);
            return;
        }
        if (id != 20) return;
        switch (mob.kind()) {
            case BEAR: burst(mob,random,12,8,4,EnumParticleTypes.CRIT,EnumParticleTypes.EXPLOSION_LARGE); break;
            case MOOSE: case MOOSE_BIG: burst(mob,random,16,8,4,EnumParticleTypes.CRIT); break;
            case CENTIPEDE: burst(mob,random,12,8,4,EnumParticleTypes.REDSTONE,EnumParticleTypes.SMOKE_NORMAL); break;
            case COCKATRICE: burst(mob,random,10,4,2,EnumParticleTypes.SPELL,EnumParticleTypes.SPELL_INSTANT,EnumParticleTypes.SPELL_MOB); break;
            case CRAGADILE: burst(mob,random,10,8,4,EnumParticleTypes.CRIT,EnumParticleTypes.CRIT_MAGIC,EnumParticleTypes.SPELL_MOB); break;
            case CRABZILLA: burst(mob,random,10,8,4,EnumParticleTypes.VILLAGER_ANGRY,EnumParticleTypes.SPELL_INSTANT,EnumParticleTypes.SPELL); break;
            case RAINBOW_CENTIPEDE: burst(mob,random,16,16,8,EnumParticleTypes.NOTE); break;
            case PHOENIX: burst(mob,random,10,8,4,EnumParticleTypes.FLAME,EnumParticleTypes.VILLAGER_ANGRY,EnumParticleTypes.LAVA); break;
            case FLAME_DRAGON: burst(mob,random,16,8,4,EnumParticleTypes.SMOKE_LARGE); break;
            case ARCTIC_SCORPION: burst(mob,random,16,8,4,EnumParticleTypes.CRIT_MAGIC); break;
            case APPLEJACK: burst(mob,random,12,4,2,EnumParticleTypes.EXPLOSION_NORMAL); break;
            case DASH_CLOUD: burst(mob,random,12,8,4,EnumParticleTypes.EXPLOSION_LARGE); break;
            case LEVIATHAN: burst(mob,random,12,8,4,EnumParticleTypes.WATER_SPLASH,EnumParticleTypes.WATER_BUBBLE); break;
            default: break;
        }
    }

    static void tick(LegacyCreature mob, Random random) {
        if (!mob.isEntityAlive()) return;
        if (mob.kind() == LegacyCreature.Kind.LEVIATHAN && mob.isInWater() && mob.ticksExisted % 2 == 0) {
            burst(mob,random,4,8,4,EnumParticleTypes.WATER_SPLASH);
        }
    }

    private static void burst(LegacyCreature mob, Random random, int count, double width, double height, EnumParticleTypes... types) {
        for (int i=0;i<count;i++) {
            double x=mob.posX+(random.nextDouble()-.5)*width;
            double y=mob.posY+2+(random.nextDouble()-.5)*height;
            double z=mob.posZ+(random.nextDouble()-.5)*width;
            for (EnumParticleTypes type : types) {
                mob.world.spawnParticle(type,x,y,z,type==EnumParticleTypes.NOTE ? random.nextDouble() : 0,.15,0);
            }
        }
    }
}
