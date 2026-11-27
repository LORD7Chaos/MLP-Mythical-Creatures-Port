package com.lord.mythical_creatures_port.entity;

import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import java.util.Random;

final class CreatureWaterMovement {
    private BlockPos destination;
    private int attackCooldown;

    void tickLeviathan(LegacyCreature mob, Random random) {
        if (attackCooldown > 0) attackCooldown--;
        mob.getNavigator().clearPath();
        EntityLivingBase target = mob.getAttackTarget();
        if (target != null && target.isEntityAlive() && !mob.petAlly(target) && !(target instanceof EntityPlayer && (((EntityPlayer)target).capabilities.disableDamage || ((EntityPlayer)target).isSpectator()))) {
            double distance = mob.getDistanceSq(target);
            if (distance < 181 && mob.getEntitySenses().canSee(target)) {
                double angle = Math.atan2(mob.posZ-target.posZ,mob.posX-target.posX);
                double pull = (20-Math.sqrt(distance));
                target.addVelocity(Math.cos(angle)*pull*.1,pull*.05*(target instanceof EntityPlayer ? 2 : 1),Math.sin(angle)*pull*.1);
            }
            double reach = 10 + target.width*.5;
            if (attackCooldown == 0 && distance < reach*reach && mob.getEntitySenses().canSee(target) && random.nextInt(3)==1) {
                mob.attackEntityAsMob(target);
                attackCooldown = 3;
            }
            BlockPos near = new BlockPos(target.posX,target.posY,target.posZ);
            if (water(mob,near)) destination = near;
            else if (water(mob,near.down())) destination = near.down();
        }
        if (destination == null || !water(mob,destination) || mob.getDistanceSqToCenter(destination)<2.1 || random.nextInt(300)==0 || mob.collidedHorizontally) {
            destination = null;
            for (int i=0;i<30;i++) {
                BlockPos candidate = new BlockPos(mob.posX+random.nextInt(29)-14,mob.posY+random.nextInt(7)-3,mob.posZ+random.nextInt(29)-14);
                if (water(mob,candidate)) { destination = candidate; break; }
            }
        }
        if (destination == null) { mob.motionX*=.6; mob.motionY*=.6; mob.motionZ*=.6; return; }
        double dx=destination.getX()+.5-mob.posX, dy=destination.getY()+.1-mob.posY, dz=destination.getZ()+.5-mob.posZ;
        mob.motionX+=(Math.signum(dx)*.4-mob.motionX)*.2;
        mob.motionY+=(Math.signum(dy)*.7-mob.motionY)*.2;
        mob.motionZ+=(Math.signum(dz)*.4-mob.motionZ)*.2;
        if (Math.abs(dx)<.5) mob.motionX*=.6;
        if (Math.abs(dz)<.5) mob.motionZ*=.6;
        if (Math.abs(dy)<.5) mob.motionY*=.6;
        mob.rotationYaw += MathHelper.wrapDegrees((float)(Math.atan2(mob.motionZ,mob.motionX)*180/Math.PI)-90F-mob.rotationYaw)*.25F;
    }

    static void seekWater(LegacyCreature mob, Random random) {
        if (mob.isInWater() || mob.getAttackTarget()!=null || random.nextInt(25)!=0) return;
        BlockPos origin = new BlockPos(mob);
        BlockPos best = null;
        double closest = Double.MAX_VALUE;

        for (int i=0;i<96;i++) {
            BlockPos p=origin.add(random.nextInt(23)-11,random.nextInt(11)-5,random.nextInt(23)-11);
            if (!water(mob,p)) continue;
            double dist=mob.getDistanceSqToCenter(p);
            if (dist<closest) { closest=dist; best=p; }
        }
        if (best!=null) mob.getNavigator().tryMoveToXYZ(best.getX()+.5,best.getY(),best.getZ()+.5,1.33D);
    }

    private static boolean water(LegacyCreature mob, BlockPos pos) {
        return pos.getY()>0 && pos.getY()<mob.world.getHeight() && mob.world.isBlockLoaded(pos) && mob.world.getBlockState(pos).getMaterial()==Material.WATER;
    }
}
