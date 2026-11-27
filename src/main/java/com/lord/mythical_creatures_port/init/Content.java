package com.lord.mythical_creatures_port.init;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = MythicalCreaturesPort.MOD_ID)
public final class Content {
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    public static final Map<String, SoundEvent> SOUNDS = new LinkedHashMap<>();
    public static final CreativeTabs TAB = new CreativeTabs(MythicalCreaturesPort.MOD_ID) {
        @Override public ItemStack createIcon() { Item icon = ITEMS.get("aurora_gem"); return icon == null ? ItemStack.EMPTY : new ItemStack(icon); }
    };

    private Content() {}

    private static ResourceLocation id(String name) { return new ResourceLocation(MythicalCreaturesPort.MOD_ID, name); }

    private static Item glint() {
        return new Item() { @Override public boolean hasEffect(ItemStack stack) { return true; } };
    }

    private static Item food(int hunger, float saturation, boolean burns, Supplier<PotionEffect[]> effects) {
        return new ItemFood(hunger, saturation, false) {
            @Override protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
                super.onFoodEaten(stack, world, player);
                if (!world.isRemote) {
                    for (PotionEffect effect : effects.get()) player.addPotionEffect(effect);
                    if (burns) player.setFire(30);
                }
            }
        };
    }

    static void item(String name, Item item) {
        item.setRegistryName(id(name));
        item.setTranslationKey(MythicalCreaturesPort.MOD_ID + "." + name);
        item.setCreativeTab(TAB);
        ITEMS.put(name, item);
    }

    private static void block(String name, Material material, SoundType sound, float hardness, float resistance, float light, Kind kind) {
        Block block = new PortBlock(material, sound, hardness, resistance, light, kind);
        block.setRegistryName(id(name));
        block.setTranslationKey(MythicalCreaturesPort.MOD_ID + "." + name);
        block.setCreativeTab(TAB);
        BLOCKS.put(name, block);
    }

    @SubscribeEvent public static void registerBlocks(RegistryEvent.Register<Block> event) {
        block("bone_block", Material.IRON, SoundType.METAL, 4.0F, 40.0F, 0.0F, Kind.NORMAL);
        block("bone_ore", Material.ROCK, SoundType.METAL, 6.0F, 40.0F, 0.0F, Kind.NORMAL);
        block("bone_brick", Material.ROCK, SoundType.METAL, 8.0F, 60.0F, 0.0F, Kind.NORMAL);
        block("bone_wall", Material.ROCK, SoundType.METAL, 12.0F, 80.0F, 0.0F, Kind.NORMAL);
        block("glow_bone", Material.ROCK, SoundType.METAL, 6.0F, 40.0F, 1.0F, Kind.NORMAL);
        block("robot_block", Material.IRON, SoundType.METAL, 80.0F, 400.0F, 0.0F, Kind.NORMAL);
        block("phoenix_block", Material.IRON, SoundType.METAL, 25.0F, 250.0F, 1.0F, Kind.NORMAL);
        block("twilicorn_block", Material.IRON, SoundType.METAL, 25.0F, 750.0F, 1.0F, Kind.TWILIGHT);
        block("bear_fur_block", Material.CLOTH, SoundType.CLOTH, 1.0F, 20.0F, 0.0F, Kind.NORMAL);
        block("apple_block", Material.GOURD, SoundType.WOOD, 2.0F, 6.0F, 0.0F, Kind.APPLE);
        block("arctic_block", Material.ICE, SoundType.GLASS, 10.0F, 50.0F, 0.0F, Kind.ARCTIC);
        block("hard_apple_block", Material.IRON, SoundType.METAL, 12.0F, 60.0F, 0.0F, Kind.HARD_APPLE);
        block("crystal_ore", Material.ROCK, SoundType.STONE, 18.0F, 8.0F, 0.0F, Kind.ORE);
        block("crystal_block", Material.IRON, SoundType.METAL, 30.0F, 45.0F, 0.4F, Kind.CRYSTAL);
        block("dark_crystal_block", Material.IRON, SoundType.METAL, 800.0F, 4000.0F, 0.0F, Kind.NORMAL);
        BLOCKS.values().forEach(event.getRegistry()::register);
    }

    @SubscribeEvent public static void registerItems(RegistryEvent.Register<Item> event) {
        item("bone_wand", new Item() { @Override public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) { if (!target.world.isRemote) target.setHealth(0.0F); return true; } });
        item("reinforced_bone", new Item());
        item("bowser_eye", new Item() { @Override public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing face, float x, float y, float z) { if (!world.isRemote) { for (int i = 0; i < 5; i++) world.addWeatherEffect(new EntityLightningBolt(world, pos.getX(), pos.getY(), pos.getZ(), false)); player.attackEntityFrom(DamageSource.GENERIC, 60.0F); } return EnumActionResult.SUCCESS; } @Override public boolean hasEffect(ItemStack stack) { return true; } });
        item("twilight_star", glint());
        item("lightning_cloud", glint());
        item("diamond_gems", glint());
        item("butterflies", glint());
        item("apples", glint());
        item("balloons", glint());
        item("bear_fur", new Item());
        item("bear_tooth", new Item());
        item("phoenix_feather", glint());
        item("crag_scale", new Item());
        item("twilicorn_bone", glint());
        item("dark_crystal", new Item());
        item("stinger", new Item());
        item("antenna", new Item());
        item("aurora_gem", glint());
        item("dash_meat", food(60, 0.5F, false, () -> new PotionEffect[]{new PotionEffect(MobEffects.SPEED, 1000, 10), new PotionEffect(MobEffects.STRENGTH, 1000, 4), new PotionEffect(MobEffects.REGENERATION, 1000, 4)}));
        item("twi_meat", food(80, 0.6F, false, () -> new PotionEffect[]{new PotionEffect(MobEffects.NIGHT_VISION, 2500, 1), new PotionEffect(MobEffects.JUMP_BOOST, 2500, 3), new PotionEffect(MobEffects.REGENERATION, 850, 127)}));
        item("derp_muffin", food(4, 0.2F, false, () -> new PotionEffect[]{new PotionEffect(MobEffects.NAUSEA, 250, 1)}));
        item("cupcakes", food(8, 0.4F, false, () -> new PotionEffect[]{new PotionEffect(MobEffects.REGENERATION, 750, 2)}));
        item("rainbow", food(1, 0.02F, true, () -> new PotionEffect[]{new PotionEffect(MobEffects.STRENGTH, 100, 0)}));
        item("hard_apple", food(12, 1.5F, false, () -> new PotionEffect[]{new PotionEffect(MobEffects.RESISTANCE, 2000, 3)}));
        Equipment.register();
        RangedItems.register();
        CreatureItems.register();
        for (Map.Entry<String, Block> entry : BLOCKS.entrySet()) {
            ItemBlock item = new ItemBlock(entry.getValue());
            item.setRegistryName(entry.getValue().getRegistryName());
            item.setCreativeTab(TAB);
            ITEMS.put(entry.getKey(), item);
        }
        ITEMS.values().forEach(event.getRegistry()::register);
    }

    @SubscribeEvent public static void registerSounds(RegistryEvent.Register<SoundEvent> event) {
        sound("aj_a");
        sound("dash_a");
        sound("rainboom");
        sound("twi_a");
        sound("beastroar");
        sound("cragadile_a");
        sound("bosshurt");
        sound("fanfare");
        sound("explodemagic");
        sound("flap_a");
        sound("trevor_a");
        sound("howl_h");
        sound("pincer_a");
        sound("roar");
        sound("twilighthurt");
        sound("growl");
        sound("toughpain");
        sound("toughdeath");
        sound("ursaroar");
        sound("lightningdeath");
        sound("windigo_a");
        SOUNDS.values().forEach(event.getRegistry()::register);
    }

    private static void sound(String name) {
        SoundEvent event = new SoundEvent(id(name));
        event.setRegistryName(id(name));
        SOUNDS.put(name, event);
    }

    private enum Kind { NORMAL, APPLE, ARCTIC, HARD_APPLE, ORE, CRYSTAL, TWILIGHT }

    private static final class PortBlock extends Block {
        private final Kind kind;
        PortBlock(Material material, SoundType sound, float hardness, float resistance, float light, Kind kind) {
            super(material);
            this.kind = kind;
            setSoundType(sound);
            setHardness(hardness);
            setResistance(resistance);
            setLightLevel(light);
            if (kind == Kind.ORE) setHarvestLevel("pickaxe", 2);
            if (kind == Kind.ARCTIC) slipperiness = 1.2F;
            if (kind == Kind.HARD_APPLE) slipperiness = 1.05F;
        }

        @Override public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return kind == Kind.ORE ? ITEMS.get("aurora_gem") : super.getItemDropped(state, random, fortune);
        }

        @Override public int getExpDrop(IBlockState state, IBlockAccess world, BlockPos pos, int fortune) {
            if (kind != Kind.ORE || pos.getY() >= 40) return 0;
            Random random = world instanceof World ? ((World) world).rand : new Random();
            return 5 + random.nextInt(2) + random.nextInt(4);
        }

        @Override public void onEntityCollision(World world, BlockPos pos, IBlockState state, Entity entity) {
            if (!world.isRemote && kind == Kind.APPLE) entity.attackEntityFrom(DamageSource.FALL, 250.0F);
        }

        @Override public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float x, float y, float z) {
            if (kind != Kind.CRYSTAL && kind != Kind.TWILIGHT) return false;
            if (!world.isRemote) {
                if (kind == Kind.CRYSTAL) player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 10, 10));
                else player.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 50, 50));
            }
            return true;
        }

        @Override public void onBlockClicked(World world, BlockPos pos, EntityPlayer player) {
            if (!world.isRemote && kind == Kind.TWILIGHT) world.addWeatherEffect(new EntityLightningBolt(world, pos.getX(), pos.getY(), pos.getZ(), false));
        }
    }
}
