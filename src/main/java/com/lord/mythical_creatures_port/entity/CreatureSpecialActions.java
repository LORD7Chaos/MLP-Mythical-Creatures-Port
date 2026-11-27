package com.lord.mythical_creatures_port.entity;

import com.lord.mythical_creatures_port.config.PortConfig;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraftforge.event.ForgeEventFactory;
import java.util.Random;

final class CreatureSpecialActions {
    private CreatureSpecialActions() {}

    static void tick(LegacyCreature mob, Random random) {
        if (mob.world.isRemote || !mob.isEntityAlive() || mob.world.getDifficulty() == EnumDifficulty.PEACEFUL) return;
        if (mob.isStaying() || mob.isBeingRidden()) return;
        EntityLivingBase target = mob.getAttackTarget();
        boolean fighting = target != null && target.isEntityAlive() && !mob.petAlly(target);
        if (PortConfig.bossAreaAttacks) {
            switch (mob.kind()) {
                case CRABZILLA:
                    float hp = mob.getHealth();
                    if (hp < 1250F && random.nextInt(6) == 1) {
                        area(mob, mob.posX, mob.posY, mob.posZ, 12, 10, hp < 250F ? 165F : hp < 750F ? 135F : 110F, 2.6, .75);
                    }
                    break;
                case URSA_MAJOR:
                    if (fighting && mob.ticksExisted % 12 == 3 && random.nextInt(6) == 1) {
                        area(mob, mob.posX, mob.posY, mob.posZ, 180, 30, 825F, 3.5, .75);
                    }
                    break;
                case SPIKEZILLA:
                    if (fighting && mob.ticksExisted % 12 == 3 && random.nextInt(3) == 1) {
                        double yaw = Math.toRadians(mob.renderYawOffset);
                        area(mob, mob.posX + 16 * Math.sin(yaw), mob.posY, mob.posZ - 16 * Math.cos(yaw), 16.5, 10, 355F, .05, .05);
                    }
                    break;
                default: break;
            }
        }
        if (PortConfig.bossBlockBreaking && fighting && mob.collidedHorizontally && mob.ticksExisted % 10 == 0) clearObstacles(mob);
    }

    static void cockatriceGaze(LegacyCreature mob) {
        if (mob.world.isRemote || mob.world.getDifficulty() == EnumDifficulty.PEACEFUL || mob.ticksExisted % 10 != 0) return;
        EntityLivingBase target = mob.getAttackTarget();
        if (target == null || !target.isEntityAlive() || mob.petAlly(target) || target instanceof LegacyCreature.Cockatrice) return;
        if (target instanceof EntityPlayer && (((EntityPlayer)target).isSpectator() || ((EntityPlayer)target).capabilities.disableDamage)) return;
        if (mob.getDistanceSq(target) > 25D*25D || !mob.getEntitySenses().canSee(target)) return;
        target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 200, 127));
    }

    static void landing(LegacyCreature mob, double descentSpeed) {
        if (!PortConfig.bossAreaAttacks || mob.world.isRemote || !mob.isEntityAlive() || mob.world.getDifficulty() == EnumDifficulty.PEACEFUL) return;
        if (mob.getAttackTarget() == null || !mob.getAttackTarget().isEntityAlive()) return;
        double factor = descentSpeed > 1.5 ? (mob.kind() == LegacyCreature.Kind.URSA_MAJOR ? 5.5 : 1.5) : 1.0;
        switch (mob.kind()) {
            case URSA_MAJOR:

                area(mob, mob.posX, mob.posY, mob.posZ, 125, 30, (float)(6600F * factor), 0, 0);
                break;
            case SPIKEZILLA:
                area(mob, mob.posX, mob.posY, mob.posZ, 25, 10, (float)(650F * factor), .05, .05);
                break;
            default: break;
        }
    }

    private static void area(LegacyCreature mob, double x, double y, double z, double radius, double vertical, float damage, double push, double lift) {
        AxisAlignedBB bounds = new AxisAlignedBB(x-radius,y-vertical,z-radius,x+radius,y+vertical,z+radius);
        for (EntityLivingBase victim : mob.world.getEntitiesWithinAABB(EntityLivingBase.class, bounds)) {
            if (victim == mob || !victim.isEntityAlive() || mob.petAlly(victim)) continue;
            if (victim instanceof LegacyCreature && ((LegacyCreature)victim).kind() == mob.kind()) continue;
            if (victim instanceof EntityPlayer && (((EntityPlayer)victim).isSpectator() || ((EntityPlayer)victim).capabilities.disableDamage)) continue;
            if (victim.attackEntityFrom(DamageSource.causeMobDamage(mob), damage) && (push != 0 || lift != 0)) {
                double angle = Math.atan2(victim.posZ-mob.posZ, victim.posX-mob.posX);
                victim.addVelocity(Math.cos(angle)*push,lift,Math.sin(angle)*push);
            }
        }
    }

    private static void clearObstacles(LegacyCreature mob) {
        switch (mob.kind()) {
            case URSA_MAJOR: case SPIKEZILLA: case HYDRA: break;
            default: return;
        }
        if (mob.isPet() || mob.isReinforcement() || !ForgeEventFactory.getMobGriefingEvent(mob.world,mob)) return;
        AxisAlignedBB box = mob.getEntityBoundingBox().grow(.35,0,.35);
        int minY = Math.max(1,MathHelper.floor(box.minY+.1));
        int maxY = Math.min(mob.world.getHeight()-1,MathHelper.floor(box.maxY));
        int minX = MathHelper.floor(box.minX), maxX = MathHelper.floor(box.maxX);
        int minZ = MathHelper.floor(box.minZ), maxZ = MathHelper.floor(box.maxZ);
        int count = 0;

        int layers = maxY-minY+1;
        if (layers <= 0) return;
        int start = (mob.ticksExisted/10)%layers;
        for (int layer=0; layer<Math.min(2,layers) && count<PortConfig.maxBossBlocksPerPass; layer++) {
            int y = minY+(start+layer)%layers;
            for (int x=minX; x<=maxX; x++) for (int z=minZ; z<=maxZ; z++) {
                if (count>=PortConfig.maxBossBlocksPerPass) return;
                BlockPos pos = new BlockPos(x,y,z);
                if (!mob.world.isBlockLoaded(pos) || !mob.world.getWorldBorder().contains(pos)) continue;
                IBlockState state = mob.world.getBlockState(pos);
                float hardness = state.getBlockHardness(mob.world,pos);
                if (state.getMaterial().isLiquid() || state.getCollisionBoundingBox(mob.world,pos) == null || hardness < 0 || hardness > 50) continue;
                if (mob.world.getTileEntity(pos) != null || !state.getBlock().canEntityDestroy(state,mob.world,pos,mob)) continue;
                if (!ForgeEventFactory.onEntityDestroyBlock(mob,pos,state)) continue;
                if (mob.world.destroyBlock(pos,false)) count++;
            }
        }
    }
}
