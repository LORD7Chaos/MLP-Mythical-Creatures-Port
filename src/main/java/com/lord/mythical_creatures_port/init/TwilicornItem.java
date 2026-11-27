package com.lord.mythical_creatures_port.init;

import com.lord.mythical_creatures_port.entity.LegacyCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

final class TwilicornItem extends Item {
    private static final List<Function<World, LegacyCreature>> SUMMONS = Arrays.asList(
        LegacyCreature.Manticore::new, LegacyCreature.Cragadile::new,
        LegacyCreature.ArcticScorpion::new, LegacyCreature.KingBowser::new,
        LegacyCreature.ThunderHooves::new, LegacyCreature.TwilightSparkle::new,
        LegacyCreature.DemonSpider::new, LegacyCreature.Centipede::new,
        LegacyCreature.Cockatrice::new, LegacyCreature.MooseBig::new,
        LegacyCreature.FlameDragon::new, LegacyCreature.Phoenix::new,
        LegacyCreature.RainbowCentipede::new, LegacyCreature.Crabzilla::new,
        LegacyCreature.IronWill::new, LegacyCreature.Bear::new,
        LegacyCreature.ToughGuy::new, LegacyCreature.Mavis::new,
        LegacyCreature.TimberWolf::new, LegacyCreature.SkullBoss::new,
        LegacyCreature.YakPrince::new, LegacyCreature.Rhinoceros::new
    );

    TwilicornItem() { setMaxStackSize(64); }

    @Override public boolean hasEffect(ItemStack stack) { return true; }

    @Override public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (!target.world.isRemote) target.setHealth(0F);
        return true;
    }

    @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (world.isRemote) return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        if (player.getCooldownTracker().hasCooldown(this)) return new ActionResult<>(EnumActionResult.FAIL, stack);
        Vec3d direction = player.getLookVec();
        double yaw = Math.toRadians(player.rotationYaw + 15F);
        double forwardX = -Math.sin(yaw), forwardZ = Math.cos(yaw);
        double sideX = Math.cos(yaw), sideZ = Math.sin(yaw);
        int spawned = 0;
        for (int i = 0; i < SUMMONS.size(); i++) {
            LegacyCreature creature = SUMMONS.get(i).apply(world);
            for (int attempt = 0; attempt < 8; attempt++) {
                double distance = 5 + (i / 5) * 7 + (attempt / 4) * 5;
                double side = ((i % 5) - 2) * 5 + ((attempt % 4) - 1.5) * 3;
                double x = player.posX + forwardX * distance + sideX * side;
                double z = player.posZ + forwardZ * distance + sideZ * side;
                double y = player.posY + 1 + (attempt % 2) * 3;
                BlockPos pos = new BlockPos(x, y, z);
                if (!world.isBlockLoaded(pos)) continue;
                creature.setLocationAndAngles(x, y, z, player.rotationYaw, player.rotationPitch);
                if (!world.checkNoEntityCollision(creature.getEntityBoundingBox()) || !world.getCollisionBoxes(creature, creature.getEntityBoundingBox()).isEmpty()) continue;
                creature.onInitialSpawn(world.getDifficultyForLocation(pos), null);
                creature.motionX = direction.x * 1.5;
                creature.motionY = direction.y * 1.5;
                creature.motionZ = direction.z * 1.5;
                if (world.spawnEntity(creature)) { spawned++; break; }
            }
        }
        if (spawned == 0) return new ActionResult<>(EnumActionResult.FAIL, stack);
        player.getCooldownTracker().setCooldown(this, 200);
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, .5F, 2F);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
