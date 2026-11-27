package com.lord.mythical_creatures_port.entity;

import com.lord.mythical_creatures_port.config.PortConfig;
import com.lord.mythical_creatures_port.entity.LegacyCreature.Kind;
import java.util.Random;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.EnumDifficulty;

final class CreatureAbilities {
    private int jumpCooldown, areaCooldown, auraCooldown, boltCooldown;

    void tick(LegacyCreature mob, Random random) {
        if (mob.world.isRemote || !mob.isEntityAlive() || mob.world.getDifficulty() == EnumDifficulty.PEACEFUL) return;
        if (jumpCooldown > 0) jumpCooldown--;
        if (areaCooldown > 0) areaCooldown--;
        if (auraCooldown > 0) auraCooldown--;
        if (boltCooldown > 0) boltCooldown--;
        updateSpeed(mob);
        if (mob.isStaying() || mob.isBeingRidden()) return;
        EntityLivingBase target = mob.getAttackTarget();
        if (target == null || !target.isEntityAlive() || !CreatureTargeting.validPlayer(target) || mob.petAlly(target)) return;
        double distance = mob.getDistanceSq(target);
        if (!mob.getEntitySenses().canSee(target)) return;
        if (boltCooldown==0) {
            if(mob.kind()==Kind.TWILIGHT_SPARKLE && distance<Math.pow(60+target.width*.5,2)) {
                target.attackEntityFrom(DamageSource.causeMobDamage(mob),2750F); target.setFire(35);
                if(PortConfig.bossAreaAttacks) wave(mob,4,10,2750,0,0);
                boltCooldown=20;
            } else if(mob.kind()==Kind.WINDIGO) {
                double x=target.posX-mob.posX,z=target.posZ-mob.posZ;
                if(x*x+z*z>750) {
                    target.attackEntityFrom(DamageSource.causeMobDamage(mob),1000F);
                    boolean visualOnly=mob.isPet() || mob.hasSummonedPlayer();
                    for(int i=0;i<2;i++) mob.world.addWeatherEffect(new net.minecraft.entity.effect.EntityLightningBolt(mob.world,target.posX,target.posY-16,target.posZ,visualOnly));
                    boltCooldown=20;
                }
            }
        }
        if (jumpCooldown == 0 && mob.onGround) {
            switch (mob.kind()) {
                case CENTIPEDE: if (random.nextInt(10)==1) leap(mob,target,.25,.10,.10,30); break;
                case IRON_WILL: if (random.nextInt(10)==1) leap(mob,target,.15,.15,.15,30); break;
                case CRAGADILE:
                    if (random.nextInt(20)==1) {
                        leap(mob,target,.75,.05,.35,40);
                        if (PortConfig.bossAreaAttacks) wave(mob,7.5,10,225,2,2.25);
                    }
                    break;
                case HYDRA:
                    if (random.nextInt(20)==1) { leap(mob,target,.75,.25,.25,30); if (PortConfig.bossAreaAttacks) wave(mob,16.5,10,295,0,0); }
                    break;
                case SPIKEZILLA:
                    if (random.nextInt(20)==1) { leap(mob,target,1.25,.05,.35,30); if (PortConfig.bossAreaAttacks) wave(mob,7.5,10,425,.05,.05); }
                    break;
                case URSA_MAJOR: if (random.nextInt(20)==1) leap(mob,target,1.25,.05,.05,30); break;
                default: break;
            }
        }
        if (mob.kind()==Kind.URSA_MAJOR && distance>300 && random.nextInt(65)==1) {
            if (target.attackEntityFrom(DamageSource.causeMobDamage(mob),100F)) target.setFire(5);
        }
        if (mob.kind()==Kind.HYDRA && distance<256 && random.nextInt(65)==1) {
            if (target.attackEntityFrom(DamageSource.causeMobDamage(mob),650F)) target.setFire(30);
        }
        if (PortConfig.bossAreaAttacks && mob.kind()==Kind.PHOENIX && distance<100 && auraCooldown==0) { wave(mob,8.2,10,195,-.25,0); auraCooldown=10; }
        if (!PortConfig.bossAreaAttacks || areaCooldown != 0) return;
        switch (mob.kind()) {
            case MOOSE_BIG:
                if (mob.getHealth()<20F && distance<64) { wave(mob,5,10,16,2.5,.25); areaCooldown=10; }
                break;
            case ARCTIC_SCORPION:
                if (random.nextInt(40)==1) { area(mob,target.posX,target.posY,target.posZ,5,5,2250,0,0); areaCooldown=40; }
                else if (distance<100) { wave(mob,6.5,10,175,4.25,.45); areaCooldown=20; }
                break;
            case APPLEJACK:
                if (distance<36) { wave(mob,5,10,275,1.25,.15); areaCooldown=20; }
                break;
            case PHOENIX:
                if (distance<Math.pow(16+target.width*.5,2)) {
                    wave(mob,25,10,275,-.25,.1); areaCooldown=20;
                }
                break;
            case RAINBOW_DASH:
                if (distance<256) { wave(mob,16,10,mob.getHealth()<150?375:275,1.75,.45); areaCooldown=20; }
                break;
            case WINDIGO:
                if (distance<2304) { wave(mob,mob.getHealth()>2500?42:48,10,750,4.75,.45); areaCooldown=30; }
                break;
            case KING_BOWSER:
                if (distance<Math.pow(5.5+target.width*.5,2)) { wave(mob,4.5,2,125,3.25,1.75); areaCooldown=20; }
                break;
            case FLAME_DRAGON:
                if (distance<400 && random.nextInt(6)==1) {

                    double a=Math.toRadians(mob.rotationYaw), fx=-Math.sin(a), fz=Math.cos(a);
                    area(mob,mob.posX-6*fx,mob.posY,mob.posZ-6*fz,4.5,10,195,1.25,.15);
                    area(mob,mob.posX+3.2*fx,mob.posY,mob.posZ+3.2*fz,2,10,225,.25,.05);
                    area(mob,mob.posX+3*fz,mob.posY,mob.posZ-3*fx,4,10,75,1,.25);
                    area(mob,mob.posX-3*fz,mob.posY,mob.posZ+3*fx,4,10,75,1,.25);
                    areaCooldown=20;
                }
                break;
            default: break;
        }
    }

    private static void updateSpeed(LegacyCreature mob) {
        double speed;
        switch (mob.kind()) {
            case APPLEJACK: speed=mob.isInWater()?.25:.45; break;
            case MAVIS: speed=mob.isInWater()?.55:.25; break;
            case CRABZILLA: speed=mob.isInWater()?.85:.35; break;
            default: return;
        }
        mob.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(speed);
    }

    private void leap(LegacyCreature mob, EntityLivingBase target, double up, double xFactor, double zFactor, int cooldown) {
        double dx=target.posX-mob.posX, dz=target.posZ-mob.posZ;

        mob.motionX+=Math.max(-3,Math.min(3,dx*xFactor));
        mob.motionY+=up;
        mob.motionZ+=Math.max(-3,Math.min(3,dz*zFactor));
        mob.isAirBorne=true;
        mob.getNavigator().clearPath();
        jumpCooldown=cooldown;
    }

    private static void wave(LegacyCreature mob,double radius,double vertical,float damage,double push,double lift) {
        area(mob,mob.posX,mob.posY,mob.posZ,radius,vertical,damage,push,lift);
    }

    private static void area(LegacyCreature mob,double x,double y,double z,double radius,double vertical,float damage,double push,double lift) {
        AxisAlignedBB box=new AxisAlignedBB(x-radius,y-vertical,z-radius,x+radius,y+vertical,z+radius);
        for (EntityLivingBase target : mob.world.getEntitiesWithinAABB(EntityLivingBase.class,box)) {
            if (target==mob || !target.isEntityAlive() || !CreatureTargeting.validPlayer(target) || mob.petAlly(target) || mob.isOnSameTeam(target)) continue;
            if (target instanceof LegacyCreature && ((LegacyCreature)target).kind()==mob.kind()) continue;
            if ((mob.isPet() || mob.hasSummonedPlayer()) && target!=mob.getAttackTarget()) continue;
            if (target.attackEntityFrom(DamageSource.causeMobDamage(mob),damage)) {
                double a=Math.atan2(target.posZ-mob.posZ,target.posX-mob.posX);
                target.addVelocity(Math.cos(a)*push,lift,Math.sin(a)*push);
            }
        }
    }
}
