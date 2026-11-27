package com.lord.mythical_creatures_port.entity;

import com.lord.mythical_creatures_port.entity.LegacyCreature.Kind;
import java.util.EnumMap;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.monster.*;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.EnumDifficulty;

final class CreatureTargeting {
    private static final EnumMap<Kind, double[]> BOUNDS = new EnumMap<>(Kind.class);
    static {
        profile(Kind.BEAR, 18, 9);
        profile(Kind.MOOSE, 12, 5);
        profile(Kind.BUFFALO, 24, 6);
        profile(Kind.RHINOCEROS, 24, 6);
        profile(Kind.TIMBER_WOLF, 24, 6);
        profile(Kind.CENTIPEDE, 12, 7);
        profile(Kind.DEMON_SPIDER, 20, 6);
        profile(Kind.ARCTIC_SCORPION, 48, 12);
        profile(Kind.COCKATRICE, 30, 15);
        profile(Kind.MANTICORE, 24, 6);
        profile(Kind.CRAGADILE, 32, 12);
        profile(Kind.RAINBOW_CENTIPEDE, 32, 6);
        profile(Kind.HYDRA, 64, 40);
        profile(Kind.FLAME_DRAGON, 40, 40);
        profile(Kind.PHOENIX, 68, 34);
        profile(Kind.CRABZILLA, 64, 64);
        profile(Kind.LEVIATHAN, 16, 10);
        profile(Kind.WINDIGO, 128, 128);
        profile(Kind.PARASPRITE, 16, 8);
        profile(Kind.SPIKEZILLA, 64, 0);
        profile(Kind.URSA_MAJOR, 64, 40);
        profile(Kind.KING_BOWSER, 16, 16);
        profile(Kind.TWILIGHT_SPARKLE, 72, 36);
        profile(Kind.RAINBOW_DASH, 96, 48);
        profile(Kind.APPLEJACK, 32, 16);
        profile(Kind.THUNDER_HOOVES, 24, 6);
        profile(Kind.YAK_PRINCE, 24, 6);
        profile(Kind.MAVIS, 14, 4);
        profile(Kind.MOOSE_BIG, 32, 8);
        profile(Kind.SKULL_BOSS, 65, 30);
        profile(Kind.IRON_WILL, 36, 18);
        profile(Kind.TOUGH_GUY, 12, 5);
        profile(Kind.DARKNESS, 64, 32);
        profile(Kind.SKULL, 45, 30);
        profile(Kind.DASH_CLOUD, 128, 64);
        profile(Kind.ROBOT_SOMBRA, 18, 9);
        profile(Kind.TWILICORN_MAGIC, 128, 64);
    }
    private CreatureTargeting() {}
    private static void profile(Kind kind, double x, double y) { BOUNDS.put(kind, new double[]{x,y}); }
    static boolean supports(Kind kind) { return BOUNDS.containsKey(kind); }
    static double range(Kind kind) { return BOUNDS.get(kind)[0]; }

    static void tick(LegacyCreature mob) {
        if (mob.world.isRemote || mob.world.getDifficulty() == EnumDifficulty.PEACEFUL || !mob.isEntityAlive()
            || mob.isPet() || mob.isReinforcement() && !mob.isPlayerMagic() || mob.isBeingRidden()) return;
        if (mob.isPlayerMagic() ? mob.ticksExisted % 5 != 0 : mob.ticksExisted % 20 != (mob.getEntityId() & 15)) return;
        double[] bounds = BOUNDS.get(mob.kind());
        EntityLivingBase old = mob.getAttackTarget();
        if (old != null && old.isEntityAlive() && !mob.petAlly(old) && !mob.isOnSameTeam(old)
            && validPlayer(old) && (eligible(mob, old) || old == mob.getRevengeTarget())
            && mob.getDistanceSq(old) <= Math.pow(Math.max(bounds[0], bounds[1]) + mob.width + 8, 2)) return;
        if (old != null) mob.setAttackTarget(null);
        EntityLivingBase nearest = null;
        double distance = Double.MAX_VALUE;
        for (EntityLivingBase candidate : mob.world.getEntitiesWithinAABB(EntityLivingBase.class,
                mob.getEntityBoundingBox().grow(bounds[0], bounds[1], bounds[0]))) {
            if (!eligible(mob,candidate) || !visible(mob,candidate)) continue;
            double d = mob.getDistanceSq(candidate);
            if (d < distance) { nearest = candidate; distance = d; }
        }
        if (nearest != null) mob.setAttackTarget(nearest);
    }

    private static boolean visible(LegacyCreature mob, EntityLivingBase target) {

        return mob.kind()==Kind.WINDIGO && (species(target)==Kind.TWILIGHT_SPARKLE || target instanceof EntityPlayer || target instanceof EntityVillager)
            || mob.getEntitySenses().canSee(target);
    }
    static boolean validPlayer(EntityLivingBase target) {
        return !(target instanceof EntityPlayer) || (!((EntityPlayer)target).isSpectator() && !((EntityPlayer)target).capabilities.disableDamage);
    }
    private static Kind species(EntityLivingBase target) { return target instanceof LegacyCreature ? ((LegacyCreature)target).kind() : null; }
    private static boolean oneOf(Kind k, Kind... options) { for (Kind option : options) if (k == option) return true; return false; }
    static boolean pony(Kind k) { return oneOf(k,Kind.TWILIGHT_SPARKLE,Kind.WINDIGO,Kind.ARCTIC_SCORPION,Kind.DARKNESS,Kind.TWILICORN_MAGIC,Kind.DASH_CLOUD); }
    private static boolean animal(Kind k) { return oneOf(k,Kind.APPLEJACK,Kind.PHOENIX,Kind.RAINBOW_DASH,Kind.TWILIGHT_SPARKLE,Kind.MAVIS,Kind.CRABZILLA,Kind.FLAME_DRAGON,Kind.COCKATRICE); }
    private static boolean monster(EntityLivingBase target, Kind k) {
        return k == null ? target instanceof EntityMob : !animal(k) && k != Kind.DASH_CLOUD;
    }
    private static boolean ordinaryMonster(EntityLivingBase t) {
        return t instanceof EntityZombie || t instanceof AbstractSkeleton || t instanceof EntityEnderman || t instanceof EntityCreeper
            || t instanceof EntitySlime || t instanceof EntitySpider || t instanceof EntityWitch || t instanceof EntityBlaze
            || t instanceof EntityGhast || t instanceof EntityGolem;
    }
    static boolean eligible(LegacyCreature mob, EntityLivingBase target) {
        if (target == mob || !target.isEntityAlive() || !validPlayer(target) || mob.petAlly(target) || mob.isOnSameTeam(target)) return false;
        Kind k = mob.kind(), other = species(target);
        if (other == k && k != Kind.HYDRA && k != Kind.SPIKEZILLA && !(k == Kind.APPLEJACK && mob.isProvoked())) return false;
        boolean mon = monster(target,other), player = target instanceof EntityPlayer, villager = target instanceof EntityVillager;
        boolean nonMob = mon || pony(other) || villager;
        switch (k) {
            case BEAR: case CRAGADILE: case KING_BOWSER: case TOUGH_GUY: return !ordinaryMonster(target);
            case MOOSE: case MOOSE_BIG: return !ordinaryMonster(target) && !oneOf(other,Kind.MOOSE,Kind.MOOSE_BIG,Kind.TIMBER_WOLF);
            case TIMBER_WOLF: return !ordinaryMonster(target) && other != Kind.MOOSE_BIG;
            case CENTIPEDE: return !ordinaryMonster(target) && other != Kind.RAINBOW_CENTIPEDE;
            case ARCTIC_SCORPION: return !ordinaryMonster(target) && !pony(other);
            case COCKATRICE: return !ordinaryMonster(target);
            case BUFFALO: return !(target instanceof EntityEnderman || target instanceof EntityCreeper) && other != Kind.THUNDER_HOOVES;
            case THUNDER_HOOVES: return other != Kind.BUFFALO;
            case IRON_WILL: return !(target instanceof EntityEnderman || target instanceof EntityCreeper) && !oneOf(other,Kind.MOOSE,Kind.MOOSE_BIG);
            case MANTICORE: case RAINBOW_CENTIPEDE: return !(target instanceof EntityCreeper) && other != Kind.CENTIPEDE;
            case HYDRA: return !(target instanceof EntityCreeper || target instanceof EntityZombie || target instanceof EntitySpider || target instanceof AbstractSkeleton);
            case PHOENIX: return mon || other == Kind.FLAME_DRAGON;
            case RAINBOW_DASH: return nonMob && !villager && !(target instanceof EntityAnimal) && !animal(other) && !oneOf(other,Kind.APPLEJACK,Kind.TWILIGHT_SPARKLE,Kind.TWILICORN_MAGIC,Kind.DASH_CLOUD);
            case APPLEJACK:
                if (other==Kind.APPLEJACK) return mob.isProvoked();
                if (other==Kind.TWILICORN_MAGIC) return false;
                if (mon) return true;
                if (villager || oneOf(other,Kind.RAINBOW_DASH,Kind.DASH_CLOUD,Kind.TWILIGHT_SPARKLE)) return mob.isProvoked();
                return !(target instanceof EntityAnimal) && !animal(other) && nonMob;
            case TWILIGHT_SPARKLE: return !player && !(target instanceof EntityAnimal) && !animal(other) && !oneOf(other,Kind.DASH_CLOUD,Kind.TWILICORN_MAGIC);
            case MAVIS: return player || nonMob;
            case FLAME_DRAGON: return other != Kind.KING_BOWSER && !(target instanceof EntityBlaze || target instanceof EntityPigZombie || target instanceof EntityMagmaCube || target instanceof EntityGhast) && (target instanceof EntityCreature || player || nonMob);
            case LEVIATHAN: return !ordinaryMonster(target) && !(target instanceof EntityDragon) && (!(target instanceof EntityCreature) || other==Kind.DASH_CLOUD);
            case WINDIGO:
                if (pony(other)) return other == Kind.TWILIGHT_SPARKLE;
                double x=target.posX-mob.posX, z=target.posZ-mob.posZ;
                return x*x+z*z<=144D*144D && (!player || mob.isProvoked());
            case PARASPRITE: return !target.isInWater() && !(target instanceof EntitySquid) && (player || nonMob);
            case DARKNESS: return !target.isInWater() && !oneOf(other,Kind.ARCTIC_SCORPION,Kind.TWILIGHT_SPARKLE,Kind.RAINBOW_DASH,Kind.APPLEJACK,Kind.WINDIGO,Kind.PARASPRITE);
            case SKULL: case SKULL_BOSS: return !oneOf(other,Kind.SKULL,Kind.SKULL_BOSS) && !(target instanceof EntityGhast);
            case DASH_CLOUD: return !player && !oneOf(other,Kind.RAINBOW_DASH,Kind.TWILIGHT_SPARKLE,Kind.APPLEJACK);
            case ROBOT_SOMBRA: return player || nonMob;
            case TWILICORN_MAGIC: return !player && !target.isInWater() && !oneOf(other,Kind.WINDIGO,Kind.ARCTIC_SCORPION,Kind.TWILIGHT_SPARKLE,Kind.RAINBOW_DASH,Kind.DASH_CLOUD,Kind.APPLEJACK,Kind.PHOENIX);
            default: return true;
        }
    }
}
