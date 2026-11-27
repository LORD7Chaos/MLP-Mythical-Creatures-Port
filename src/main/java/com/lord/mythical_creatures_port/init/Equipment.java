package com.lord.mythical_creatures_port.init;

import com.google.common.collect.Multimap;
import com.google.common.collect.HashMultimap;
import com.lord.mythical_creatures_port.entity.MagicShot;
import com.lord.mythical_creatures_port.entity.LegacyCreature;
import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFarmland;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.*;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = MythicalCreaturesPort.MOD_ID)
public final class Equipment {
    private Equipment() {}

    static void register() {
        Item.ToolMaterial bone = EnumHelper.addToolMaterial("MCP_REINFORCED", 3, 22800, 26F, 596F, 22);
        Item.ToolMaterial twilicorn = EnumHelper.addToolMaterial("MCP_TWILIGHT", 3, 12500, 32F, 696F, 250);
        Item.ToolMaterial apple = EnumHelper.addToolMaterial("MCP_APPLE", 3, 2000, 12F, 121F, 12);
        Item.ToolMaterial bear = EnumHelper.addToolMaterial("MCP_BEAR", 2, 820, 3.9F, 8F, 8);
        Item.ToolMaterial aj = EnumHelper.addToolMaterial("MCP_APPLEJACK", 3, 22500, 30F, 846F, 10);
        Item.ToolMaterial yoshi = EnumHelper.addToolMaterial("MCP_WOW", 3, 7000, 22F, 746F, 16);
        Item.ToolMaterial dash = EnumHelper.addToolMaterial("MCP_DASH", 3, 3750, 14F, 171F, 18);
        Item.ToolMaterial crag = EnumHelper.addToolMaterial("MCP_CRAG", 3, 6500, 14F, 321F, 8);
        Item.ToolMaterial alicorn = EnumHelper.addToolMaterial("MCP_ALICORN", 3, 37500, 48F, 1746F, 250);
        Item.ToolMaterial random = EnumHelper.addToolMaterial("MCP_RANDOM2", 2, 750, 4.2F, 5F, 10);
        Item.ToolMaterial crystal = EnumHelper.addToolMaterial("MCP_CRYSTALSET", 3, 27000, 15F, 171F, 250);
        Item.ToolMaterial ursa = EnumHelper.addToolMaterial("MCP_URSAWEP", 3, 42000, 50F, 1996F, 2);
        Item.ToolMaterial dirt = EnumHelper.addToolMaterial("MCP_DIRTT", 1, 0, 1F, -2F, 1);
        Content.item("bone_sword", new Sword(bone, "bone", false));
        Content.item("bone_pickaxe", new Pick(bone, false));
        Content.item("bone_hoe", new Hoe(bone, 0));
        Content.item("bone_axe", new Axe(bone, false));
        Content.item("bone_shovel", new Shovel(bone, false));
        Content.item("twilicorn_sword", new Sword(twilicorn, "twilicorn", true));
        Content.item("twilicorn_pickaxe", new Pick(twilicorn, true));
        Content.item("twilicorn_hoe", new Hoe(twilicorn, 0));
        Content.item("twilicorn_axe", new Axe(twilicorn, true));
        Content.item("twilicorn_shovel", new Shovel(twilicorn, true));
        Content.item("apple_sword", new Sword(apple, "apple", false));
        Content.item("apple_pickaxe", new Pick(apple, false));
        Content.item("apple_hoe", new Hoe(apple, 2));
        Content.item("apple_axe", new Axe(apple, false));
        Content.item("apple_shovel", new Shovel(apple, false));
        Content.item("bear_sword", new Sword(bear, "bear", false));
        Content.item("bear_pickaxe", new Pick(bear, false));
        Content.item("bear_hoe", new Hoe(bear, 0));
        Content.item("bear_axe", new Axe(bear, false));
        Content.item("bear_shovel", new Shovel(bear, false));
        Content.item("aj_sword", new Sword(aj, "aj", true));
        Content.item("aj_pickaxe", new Pick(aj, false));
        Content.item("aj_hoe", new Hoe(aj, 3));
        Content.item("aj_axe", new Axe(aj, false));
        Content.item("aj_shovel", new Shovel(aj, false));
        Content.item("yoshi_sword", new Sword(yoshi, "yoshi", false));
        Content.item("dash_sword", new Sword(dash, "dash", false));
        Content.item("crag_hammer", new Sword(crag, "crag", false));
        Content.item("alicorn_sword", new Sword(alicorn, "alicorn", false));
        Content.item("dagger", new Sword(random, "dagger", false));
        Content.item("digger", new Pick(random, false));
        Content.item("crystal_sword", new Sword(crystal, "crystal", true));
        Content.item("ursa_claws", new Sword(ursa, "ursa", false));
        Content.item("dirt_sword", new Sword(dirt, "dirt", false));
        ItemArmor.ArmorMaterial boneArmor = EnumHelper.addArmorMaterial("MCP_BONE_ARMOR", MythicalCreaturesPort.MOD_ID + ":bone", 2275, new int[] {12, 28, 32, 12}, 18, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0F);
        Content.item("bone_helmet", new Armor(boneArmor, EntityEquipmentSlot.HEAD, "bone", 20, 0, 0, false));
        Content.item("bone_chestplate", new Armor(boneArmor, EntityEquipmentSlot.CHEST, "bone", 60, 0, 0, false));
        Content.item("bone_leggings", new Armor(boneArmor, EntityEquipmentSlot.LEGS, "bone", 40, 0, 0, false));
        Content.item("bone_boots", new Armor(boneArmor, EntityEquipmentSlot.FEET, "bone", 20, 0, 0, false));
        ItemArmor.ArmorMaterial twilicornArmor = EnumHelper.addArmorMaterial("MCP_TWILICORN_ARMOR", MythicalCreaturesPort.MOD_ID + ":twilicorn", 1775, new int[] {16, 32, 40, 16}, 275, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0F);
        Content.item("twilicorn_helmet", new Armor(twilicornArmor, EntityEquipmentSlot.HEAD, "twilicorn", 25, -0.75, 0, true));
        Content.item("twilicorn_chestplate", new Armor(twilicornArmor, EntityEquipmentSlot.CHEST, "twilicorn", 45, -0.75, 0, true));
        Content.item("twilicorn_leggings", new Armor(twilicornArmor, EntityEquipmentSlot.LEGS, "twilicorn", 30, -0.75, 0, true));
        Content.item("twilicorn_boots", new Armor(twilicornArmor, EntityEquipmentSlot.FEET, "twilicorn", 20, -0.75, 0, true));
        ItemArmor.ArmorMaterial rdArmor = EnumHelper.addArmorMaterial("MCP_RD_ARMOR", MythicalCreaturesPort.MOD_ID + ":rd", 1725, new int[] {14, 28, 36, 14}, 25, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0F);
        Content.item("rd_helmet", new Armor(rdArmor, EntityEquipmentSlot.HEAD, "rd", 25, 0, 0.1, true));
        Content.item("rd_chestplate", new Armor(rdArmor, EntityEquipmentSlot.CHEST, "rd", 45, 0, 0.2, true));
        Content.item("rd_leggings", new Armor(rdArmor, EntityEquipmentSlot.LEGS, "rd", 30, 0, 0.15, true));
        Content.item("rd_boots", new Armor(rdArmor, EntityEquipmentSlot.FEET, "rd", 20, 0, 0.1, true));
        ItemArmor.ArmorMaterial darkArmor = EnumHelper.addArmorMaterial("MCP_DARK_ARMOR", MythicalCreaturesPort.MOD_ID + ":dark", 6245, new int[] {14, 32, 38, 14}, 10, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0F);
        Content.item("dark_helmet", new Armor(darkArmor, EntityEquipmentSlot.HEAD, "dark", 40, 0, 0, false));
        Content.item("dark_chestplate", new Armor(darkArmor, EntityEquipmentSlot.CHEST, "dark", 100, 0, 0, false));
        Content.item("dark_leggings", new Armor(darkArmor, EntityEquipmentSlot.LEGS, "dark", 80, 0, 0, false));
        Content.item("dark_boots", new Armor(darkArmor, EntityEquipmentSlot.FEET, "dark", 40, 0, 0, false));
        ItemArmor.ArmorMaterial appleArmor = EnumHelper.addArmorMaterial("MCP_APPLE_ARMOR", MythicalCreaturesPort.MOD_ID + ":apple", 675, new int[] {7, 14, 15, 7}, 10, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0F);
        Content.item("apple_helmet", new Armor(appleArmor, EntityEquipmentSlot.HEAD, "apple", 15, 0.25, 0, false));
        Content.item("apple_chestplate", new Armor(appleArmor, EntityEquipmentSlot.CHEST, "apple", 40, 0.25, 0, false));
        Content.item("apple_leggings", new Armor(appleArmor, EntityEquipmentSlot.LEGS, "apple", 30, 0.25, 0, false));
        Content.item("apple_boots", new Armor(appleArmor, EntityEquipmentSlot.FEET, "apple", 15, 0.25, 0, false));
        ItemArmor.ArmorMaterial bearArmor = EnumHelper.addArmorMaterial("MCP_BEAR_ARMOR", MythicalCreaturesPort.MOD_ID + ":bear", 175, new int[] {2, 6, 7, 3}, 15, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0F);
        Content.item("bear_helmet", new Armor(bearArmor, EntityEquipmentSlot.HEAD, "bear", 5, 0, 0, false));
        Content.item("bear_chestplate", new Armor(bearArmor, EntityEquipmentSlot.CHEST, "bear", 5, 0, 0, false));
        Content.item("bear_leggings", new Armor(bearArmor, EntityEquipmentSlot.LEGS, "bear", 5, 0, 0, false));
        Content.item("bear_boots", new Armor(bearArmor, EntityEquipmentSlot.FEET, "bear", 5, 0, 0, false));
        ItemArmor.ArmorMaterial ajArmor = EnumHelper.addArmorMaterial("MCP_AJ_ARMOR", MythicalCreaturesPort.MOD_ID + ":aj", 2250, new int[] {20, 40, 50, 20}, 8, SoundEvents.ITEM_ARMOR_EQUIP_GENERIC, 0F);
        Content.item("aj_helmet", new Armor(ajArmor, EntityEquipmentSlot.HEAD, "aj", 35, 0.25, 0, false));
        Content.item("aj_chestplate", new Armor(ajArmor, EntityEquipmentSlot.CHEST, "aj", 60, 0.25, 0, false));
        Content.item("aj_leggings", new Armor(ajArmor, EntityEquipmentSlot.LEGS, "aj", 50, 0.25, 0, false));
        Content.item("aj_boots", new Armor(ajArmor, EntityEquipmentSlot.FEET, "aj", 35, 0.25, 0, false));
    }

    private static final class Pick extends ItemPickaxe {
        private final boolean glint;
        Pick(ToolMaterial material, boolean glint) { super(material); this.glint = glint; }
        @Override public boolean hasEffect(ItemStack stack) { return glint || super.hasEffect(stack); }
    }

    private static final class Axe extends ItemAxe {
        private final boolean glint;
        Axe(ToolMaterial material, boolean glint) { super(material, material.getAttackDamage() + 3F, -3F); this.glint = glint; }
        @Override public boolean hasEffect(ItemStack stack) { return glint || super.hasEffect(stack); }
    }

    private static final class Shovel extends ItemSpade {
        private final boolean glint;
        Shovel(ToolMaterial material, boolean glint) { super(material); this.glint = glint; }
        @Override public boolean hasEffect(ItemStack stack) { return glint || super.hasEffect(stack); }
    }

    private static final class Hoe extends ItemHoe {
        private final int radius;
        private final float hoeDamage;
        Hoe(ToolMaterial material, int radius) { super(material); this.radius = radius; this.hoeDamage = material.getAttackDamage(); }
        @Override public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
            Multimap<String, AttributeModifier> result = HashMultimap.create(super.getAttributeModifiers(slot, stack));
            if (slot == EntityEquipmentSlot.MAINHAND) {
                result.removeAll(SharedMonsterAttributes.ATTACK_DAMAGE.getName());
                result.removeAll(SharedMonsterAttributes.ATTACK_SPEED.getName());
                result.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(), new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", hoeDamage - 1F, 0));
                result.put(SharedMonsterAttributes.ATTACK_SPEED.getName(), new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", -3F, 0));
            }
            return result;
        }
        @Override public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float x, float y, float z) {
            if (radius == 0) return super.onItemUse(player, world, pos, hand, side, x, y, z);
            ItemStack stack = player.getHeldItem(hand);
            if (!player.canPlayerEdit(pos.offset(side), side, stack) || side == EnumFacing.DOWN || !tillable(world, pos)) return EnumActionResult.PASS;
            int result = net.minecraftforge.event.ForgeEventFactory.onHoeUse(stack, player, world, pos);
            if (result != 0) return result > 0 ? EnumActionResult.SUCCESS : EnumActionResult.FAIL;
            if (!world.isRemote) {
                for (BlockPos p : BlockPos.getAllInBox(pos.add(-radius, -radius, -radius), pos.add(radius, radius, radius))) {
                    if (tillable(world, p) && world.isBlockModifiable(player, p) && player.canPlayerEdit(p.up(), EnumFacing.UP, stack)) {
                        world.setBlockState(p, Blocks.FARMLAND.getDefaultState().withProperty(BlockFarmland.MOISTURE, 7), 3);
                    }
                }
                stack.damageItem(1, player);
            }
            world.playSound(player, pos, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1F, 1F);
            return EnumActionResult.SUCCESS;
        }
        private boolean tillable(World world, BlockPos pos) {
            Block block = world.getBlockState(pos).getBlock();
            return (block == Blocks.GRASS || block == Blocks.DIRT) && world.isAirBlock(pos.up());
        }
    }

    private static final class Sword extends ItemSword {
        private final String kind;
        private final boolean glint;
        Sword(ToolMaterial material, String kind, boolean glint) { super(material); this.kind = kind; this.glint = glint; }
        @Override public boolean hasEffect(ItemStack stack) { return glint || super.hasEffect(stack); }
        @Override public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
            if (!target.world.isRemote) {
                switch (kind) {
                    case "apple": case "aj":
                        int factor = kind.equals("aj") ? 5 : 3;
                        int amp = kind.equals("aj") ? 40 : 20;
                        target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, (10 + target.world.rand.nextInt(10)) * factor, amp));
                        target.addPotionEffect(new PotionEffect(MobEffects.MINING_FATIGUE, (10 + target.world.rand.nextInt(10)) * factor, amp));
                        break;
                    case "dirt": target.addPotionEffect(new PotionEffect(MobEffects.NAUSEA, (10 + target.world.rand.nextInt(10)) * 3, 20)); break;
                    case "crag": target.addVelocity(0, target.world.rand.nextFloat() * 6F, 0); target.velocityChanged = true; break;
                    case "crystal": target.attackEntityFrom(DamageSource.STARVE, 525F); break;
                    case "dash": target.attackEntityFrom(DamageSource.OUT_OF_WORLD, 175F); break;
                }
            }
            return kind.equals("dirt") || super.hitEntity(stack, target, attacker);
        }
        @Override public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            MagicShot.Kind shot;
            switch (kind) {
                case "bone": shot = MagicShot.Kind.FIRE; break;
                case "dash": shot = MagicShot.Kind.RAINBOW; break;
                case "twilicorn": shot = MagicShot.Kind.TWILIGHT; break;
                default: return super.onItemRightClick(world, player, hand);
            }
            int cost = kind.equals("dash") ? 2 : 1;
            if (kind.equals("twilicorn") && stack.getMaxDamage() - stack.getItemDamage() <= 1) return new ActionResult<>(EnumActionResult.PASS, stack);
            if (!world.isRemote && (kind.equals("twilicorn") ? LegacyCreature.launchPlayerMagic(world,player) : MagicShot.fire(world, player, shot))) stack.damageItem(cost, player);
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        @Override public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
            if (!(entity instanceof EntityPlayer) || entity.world.isRemote) return false;
            EntityPlayer player = (EntityPlayer) entity;
            if (player.getHeldItemMainhand() != stack) return false;
            MagicShot.Kind shot;
            switch (kind) {
                case "bone": shot = MagicShot.Kind.SLASH_BONE; break;
                case "twilicorn": shot = MagicShot.Kind.SLASH_TWILIGHT; break;
                case "dash": shot = MagicShot.Kind.SLASH_DASH; break;
                case "aj": shot = MagicShot.Kind.SLASH_APPLE; break;
                case "crystal": shot = MagicShot.Kind.SLASH_CRYSTAL; break;
                case "alicorn": shot = MagicShot.Kind.SLASH_ALICORN; break;
                case "ursa": shot = MagicShot.Kind.SLASH_URSA; break;
                default: return false;
            }
            if (MagicShot.fire(entity.world, entity, shot)) stack.damageItem(1, entity);
            return false;
        }
        @Override public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
            if (!kind.equals("twilicorn")) return super.itemInteractionForEntity(stack, player, target, hand);
            if (!target.world.isRemote) target.setHealth(target.getHealth() / 4F);
            return true;
        }
        @Override public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float x, float y, float z) {
            if (!kind.equals("yoshi")) return super.onItemUse(player, world, pos, hand, side, x, y, z);
            if (!world.isRemote) {
                for (int i = 0; i < 4; i++) world.addWeatherEffect(new EntityLightningBolt(world, pos.getX(), pos.getY(), pos.getZ(), false));
                world.newExplosion(null, pos.getX(), pos.getY(), pos.getZ(), 16F, false, true);
                if (world.isAirBlock(pos) && Blocks.FIRE.canPlaceBlockAt(world, pos)) world.setBlockState(pos, Blocks.FIRE.getDefaultState());
            }
            return EnumActionResult.SUCCESS;
        }
    }

    private static final class Armor extends ItemArmor {
        private final String set;
        private final boolean glint;
        private final double health, knockback, speed;
        Armor(ArmorMaterial material, EntityEquipmentSlot slot, String set, double health, double knockback, double speed, boolean glint) {
            super(material, 0, slot);
            this.set = set; this.health = health; this.knockback = knockback; this.speed = speed; this.glint = glint;
        }
        @Override public String getArmorTexture(ItemStack stack, Entity entity, EntityEquipmentSlot slot, String type) {
            return MythicalCreaturesPort.MOD_ID + ":textures/models/armor/" + set + "layer" + (slot == EntityEquipmentSlot.LEGS ? 2 : 1) + ".png";
        }
        @Override public boolean hasEffect(ItemStack stack) { return glint || super.hasEffect(stack); }
        @Override public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
            Multimap<String, AttributeModifier> result = HashMultimap.create(super.getAttributeModifiers(slot, stack));
            if (slot == armorType) {
                attribute(result, slot, SharedMonsterAttributes.MAX_HEALTH.getName(), health);
                attribute(result, slot, SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName(), knockback);
                attribute(result, slot, SharedMonsterAttributes.MOVEMENT_SPEED.getName(), speed);
            }
            return result;
        }
        private void attribute(Multimap<String, AttributeModifier> result, EntityEquipmentSlot slot, String name, double amount) {
            if (amount == 0) return;
            UUID id = UUID.nameUUIDFromBytes((MythicalCreaturesPort.MOD_ID + ":" + slot.getName() + ":" + name).getBytes(StandardCharsets.UTF_8));
            result.put(name, new AttributeModifier(id, "Mythical equipment " + name, amount, 0));
        }
    }

    private static boolean rd(EntityPlayer p, EntityEquipmentSlot slot) {
        Item item = p.getItemStackFromSlot(slot).getItem();
        return item instanceof Armor && ((Armor) item).set.equals("rd");
    }

    @SubscribeEvent public static void flight(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        EntityPlayer p = event.player;
        if (p.isDead) return;
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        int pieces = 0;
        for (EntityEquipmentSlot slot : new EntityEquipmentSlot[]{EntityEquipmentSlot.HEAD, EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET}) if (rd(p, slot)) pieces++;
        NBTTagCompound data = p.getEntityData();
        String owned = "mcp_rd_flight", saved = "mcp_rd_old_speed", changed = "mcp_rd_speed_changed";
        boolean vanillaFlight = p.isCreative() || p.isSpectator();
        boolean sync = false;
        boolean dashSword = false;
        for (int i = 0; i < p.inventory.getSizeInventory(); i++) {
            if (p.inventory.getStackInSlot(i).getItem() == Content.ITEMS.get("dash_sword")) { dashSword = true; break; }
        }
        if (pieces > 0 || dashSword) {
            if (!p.capabilities.allowFlying) { p.capabilities.allowFlying = true; data.setBoolean(owned, true); sync = true; }
            if (!data.getBoolean(changed)) { data.setFloat(saved, p.capabilities.getFlySpeed()); data.setBoolean(changed, true); }
            float speed = dashSword ? 2F : (p.capabilities.isFlying && p.isSprinting() ? new float[]{0, .15F, .35F, .5F, .6F}[pieces] : pieces * .1F);
            if (dashSword) p.fallDistance = 0F;
            if (Math.abs(p.capabilities.getFlySpeed() - speed) > .00001F) { p.capabilities.setFlySpeed(speed); sync = true; }
            if (rd(p, EntityEquipmentSlot.FEET)) p.addPotionEffect(new PotionEffect(MobEffects.JUMP_BOOST, 20, 2, true, false));
        } else {
            if (data.getBoolean(owned)) {
                if (!vanillaFlight) { p.capabilities.allowFlying = false; p.capabilities.isFlying = false; sync = true; }
                data.removeTag(owned);
            }
            if (data.getBoolean(changed)) { p.capabilities.setFlySpeed(data.getFloat(saved)); data.removeTag(saved); data.removeTag(changed); sync = true; }
        }
        if (sync) p.sendPlayerAbilities();
    }
}
