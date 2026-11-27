package com.lord.mythical_creatures_port.entity;

import java.util.Random;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EnumDifficulty;

final class CreatureReinforcements {
    private CreatureReinforcements() {}

    static void tick(LegacyCreature parent, Random random) {
        if (parent.world.isRemote || parent.world.getDifficulty() == EnumDifficulty.PEACEFUL) return;
        EntityLivingBase target = parent.getAttackTarget();
        if (target == null || !target.isEntityAlive() || parent.petAlly(target) || parent.getDistanceSq(target) > 64 * 64) return;
        switch (parent.kind()) {
            case RAINBOW_CENTIPEDE:
                if (random.nextInt(160) == 0) spawn(parent, target, LegacyCreature.Kind.CENTIPEDE, 1, 8, random);
                break;
            case THUNDER_HOOVES:
                if (random.nextInt(48) == 0) spawn(parent, target, LegacyCreature.Kind.BUFFALO, 1, 8, random);
                break;
            case TIMBER_WOLF:
                if (parent.getHealth() < 15F && random.nextInt(120) == 0) spawn(parent, target, LegacyCreature.Kind.TIMBER_WOLF, 1, 4, random);
                break;
            case WINDIGO:
                if (random.nextInt(75) == 0) spawn(parent, target, LegacyCreature.Kind.ARCTIC_SCORPION, 1, 4, random);
                if (random.nextInt(125) == 0) {
                    int count = parent.getHealth() <= 750F ? 10 : parent.getHealth() < 2500F ? 8 : 5;
                    spawn(parent, target, LegacyCreature.Kind.DARKNESS, count, 20, random);
                }
                break;
            case TWILIGHT_SPARKLE:
                if (random.nextInt(475) == 0) spawn(parent, target, LegacyCreature.Kind.TWILICORN_MAGIC, 12, 16, random);
                break;
            default: break;
        }
    }

    private static void spawn(LegacyCreature parent, EntityLivingBase target, LegacyCreature.Kind kind, int requested, int cap, Random random) {
        AxisAlignedBB area = parent.getEntityBoundingBox().grow(96);
        int existing = 0;
        for (LegacyCreature creature : parent.world.getEntitiesWithinAABB(LegacyCreature.class, area)) {
            if (creature.isEntityAlive() && creature.kind() == kind && creature.hasSummoner(parent.getUniqueID())) existing++;
        }
        int count = Math.min(requested, Math.max(0, cap - existing));
        for (int i = 0; i < count; i++) {
            LegacyCreature child = create(parent, kind);
            if (child == null) return;
            child.markReinforcement(parent, kind == LegacyCreature.Kind.TWILICORN_MAGIC ? 1200 : 2400);
            boolean airborne = kind == LegacyCreature.Kind.DARKNESS || kind == LegacyCreature.Kind.TWILICORN_MAGIC;
            double centerX = airborne ? parent.posX : (parent.posX + target.posX) * .5;
            double centerZ = airborne ? parent.posZ : (parent.posZ + target.posZ) * .5;
            double centerY = airborne ? parent.posY + (parent.kind() == LegacyCreature.Kind.WINDIGO ? 14 : 1) : (parent.posY + target.posY) * .5 + 1;
            boolean placed = false;
            for (int attempt = 0; attempt < 12; attempt++) {
                double x = centerX + random.nextInt(13) - 6;
                double z = centerZ + random.nextInt(13) - 6;
                double y = Math.max(1, Math.min(parent.world.getHeight() - child.height - 1, centerY));
                BlockPos pos = new BlockPos(x, y, z);
                if (!parent.world.isBlockLoaded(pos)) continue;
                if (!airborne) {
                    BlockPos ground = pos;
                    for (int down = 0; down < 12 && ground.getY() > 1 && !parent.world.getBlockState(ground.down()).getMaterial().isSolid(); down++) ground = ground.down();
                    if (!parent.world.getBlockState(ground.down()).getMaterial().isSolid()) continue;
                    y = ground.getY();
                }
                child.setLocationAndAngles(x, y, z, random.nextFloat() * 360F, 0F);
                if (!parent.world.getCollisionBoxes(child, child.getEntityBoundingBox()).isEmpty() || !parent.world.checkNoEntityCollision(child.getEntityBoundingBox(), child) || parent.world.containsAnyLiquid(child.getEntityBoundingBox())) continue;
                placed = true;
                break;
            }
            if (placed && parent.world.spawnEntity(child)) child.setAttackTarget(target);
        }
    }

    private static LegacyCreature create(LegacyCreature parent, LegacyCreature.Kind kind) {
        switch (kind) {
            case CENTIPEDE: return new LegacyCreature.Centipede(parent.world);
            case BUFFALO: return new LegacyCreature.Buffalo(parent.world);
            case TIMBER_WOLF: return new LegacyCreature.TimberWolf(parent.world);
            case ARCTIC_SCORPION: return new LegacyCreature.ArcticScorpion(parent.world);
            case DARKNESS: return new LegacyCreature.Darkness(parent.world);
            case TWILICORN_MAGIC: return new LegacyCreature.TwilicornMagic(parent.world);
            default: return null;
        }
    }
}
