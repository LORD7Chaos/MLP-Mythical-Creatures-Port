package com.lord.mythical_creatures_port.init;

import com.lord.mythical_creatures_port.entity.MagicShot;
import com.lord.mythical_creatures_port.entity.LegacyCreature;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

final class RangedItems {
    private RangedItems() {}
    static void register() {
        Content.item("phoenix_bow", new Launcher(MagicShot.Kind.PHOENIX, 2500, false));
        Content.item("twilicorn_bow", new Launcher(MagicShot.Kind.TWILICORN, 1750, true));
        Content.item("mavis_orb", new Item() {
            @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
                ItemStack stack = player.getHeldItem(hand);
                if (!world.isRemote && MagicShot.fire(world, player, MagicShot.Kind.MAVIS) && !player.capabilities.isCreativeMode) stack.shrink(1);
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }
        });
        Content.item("bowser_rod", new Item() {
            @Override public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float x, float y, float z) {
                if (!w.isRemote) {
                    for (int i=0;i<4;i++) w.addWeatherEffect(new EntityLightningBolt(w,pos.getX(),pos.getY(),pos.getZ(),false));
                    w.newExplosion(p,pos.getX(),pos.getY(),pos.getZ(),4F,true,w.getGameRules().getBoolean("mobGriefing"));
                    if (pos.getY()>0) p.attackEntityFrom(DamageSource.GENERIC,pos.getY()/2F);
                    if (w.isAirBlock(pos) && Blocks.FIRE.canPlaceBlockAt(w,pos)) w.setBlockState(pos,Blocks.FIRE.getDefaultState());
                }
                return EnumActionResult.SUCCESS;
            }
        });
        Content.item("friendship", new Item() {
            @Override public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) { if (!target.world.isRemote) target.setHealth(0F); return true; }
        });
        Content.item("luna_eclipse", new Item().setMaxStackSize(64));
        Content.item("twilicorn_item", new TwilicornItem());
        Content.item("unstable_item", new Item() {
            @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
                ItemStack stack = player.getHeldItem(hand);
                if (world.isRemote) return new ActionResult<>(EnumActionResult.SUCCESS, stack);
                LegacyCreature.Darkness creature = new LegacyCreature.Darkness(world);
                double yaw = Math.toRadians(player.rotationYawHead + 15F);
                creature.setLocationAndAngles(player.posX - 2.5*Math.sin(yaw), player.posY+1.65, player.posZ+2.5*Math.cos(yaw), player.rotationYaw, player.rotationPitch);
                if (!world.checkNoEntityCollision(creature.getEntityBoundingBox()) || !world.getCollisionBoxes(creature,creature.getEntityBoundingBox()).isEmpty()) return new ActionResult<>(EnumActionResult.FAIL, stack);
                Vec3d look = player.getLookVec().scale(3D);
                creature.motionX = look.x + (world.rand.nextFloat()-world.rand.nextFloat())*.05;
                creature.motionY = look.y + (world.rand.nextFloat()-world.rand.nextFloat())*.05;
                creature.motionZ = look.z + (world.rand.nextFloat()-world.rand.nextFloat())*.05;
                if (!world.spawnEntity(creature)) return new ActionResult<>(EnumActionResult.FAIL, stack);
                player.playSound(SoundEvents.ENTITY_GENERIC_EXPLODE,.5F,2F);
                if (!player.capabilities.isCreativeMode) stack.shrink(1);
                return new ActionResult<>(EnumActionResult.SUCCESS, stack);
            }
        });
    }
    private static final class Launcher extends Item {
        private final MagicShot.Kind kind; private final boolean glint;
        Launcher(MagicShot.Kind kind,int durability,boolean glint) { this.kind=kind; this.glint=glint; setMaxStackSize(1); setMaxDamage(durability); }
        @Override public boolean hasEffect(ItemStack stack) { return glint || super.hasEffect(stack); }
        @Override public int getMaxItemUseDuration(ItemStack stack) { return kind==MagicShot.Kind.PHOENIX ? 22500 : 72000; }
        @Override public int getItemEnchantability() { return 1; }
        @Override public boolean canApplyAtEnchantingTable(ItemStack stack, net.minecraft.enchantment.Enchantment enchantment) { return enchantment == Enchantments.INFINITY || super.canApplyAtEnchantingTable(stack,enchantment); }
        @Override public ActionResult<ItemStack> onItemRightClick(World world,EntityPlayer player,EnumHand hand) {
            ItemStack stack=player.getHeldItem(hand);

            if (!player.capabilities.isCreativeMode && EnchantmentHelper.getEnchantmentLevel(Enchantments.INFINITY,stack)==0 && !player.inventory.hasItemStack(new ItemStack(Items.ARROW))) return new ActionResult<>(EnumActionResult.FAIL,stack);
            if (!world.isRemote && MagicShot.fire(world,player,kind)) stack.damageItem(1,player);
            return new ActionResult<>(EnumActionResult.SUCCESS,stack);
        }
    }
}
