package com.lord.mythical_creatures_port.init;

import com.lord.mythical_creatures_port.entity.LegacyCreature;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import java.util.function.Function;

final class CreatureItems {
    static void register() {
        Content.item("rhino_horn",new Item());
        Content.item("bowser_bone",new Item());
        Content.item("yak_horn",new Item());
        Content.item("egg_bear",new Egg(LegacyCreature.Bear::new));
        Content.item("egg_moose",new Egg(LegacyCreature.Moose::new));
        Content.item("egg_buffalo",new Egg(LegacyCreature.Buffalo::new));
        Content.item("egg_rhinoceros",new Egg(LegacyCreature.Rhinoceros::new));
        Content.item("egg_timber_wolf",new Egg(LegacyCreature.TimberWolf::new));
        Content.item("egg_centipede",new Egg(LegacyCreature.Centipede::new));
        Content.item("egg_demon_spider",new Egg(LegacyCreature.DemonSpider::new));
        Content.item("egg_arctic_scorpion",new Egg(LegacyCreature.ArcticScorpion::new));
        Content.item("egg_cockatrice",new Egg(LegacyCreature.Cockatrice::new));
        Content.item("egg_manticore",new Egg(LegacyCreature.Manticore::new));
        Content.item("egg_cragadile",new Egg(LegacyCreature.Cragadile::new));
        Content.item("egg_rainbow_centipede",new Egg(LegacyCreature.RainbowCentipede::new));
        Content.item("egg_hydra",new Egg(LegacyCreature.Hydra::new));
        Content.item("egg_flame_dragon",new Egg(LegacyCreature.FlameDragon::new));
        Content.item("egg_phoenix",new Egg(LegacyCreature.Phoenix::new));
        Content.item("egg_crabzilla",new Egg(LegacyCreature.Crabzilla::new));
        Content.item("egg_leviathan",new Egg(LegacyCreature.Leviathan::new));
        Content.item("egg_windigo",new Egg(LegacyCreature.Windigo::new));
        Content.item("egg_parasprite",new Egg(LegacyCreature.Parasprite::new));
        Content.item("egg_spikezilla",new Egg(LegacyCreature.Spikezilla::new));
        Content.item("egg_ursa_major",new Egg(LegacyCreature.UrsaMajor::new));
        Content.item("egg_king_bowser",new Egg(LegacyCreature.KingBowser::new));
        Content.item("egg_twilight_sparkle",new Egg(LegacyCreature.TwilightSparkle::new));
        Content.item("egg_rainbow_dash",new Egg(LegacyCreature.RainbowDash::new));
        Content.item("egg_applejack",new Egg(LegacyCreature.AppleJack::new));
        Content.item("egg_thunder_hooves",new Egg(LegacyCreature.ThunderHooves::new));
        Content.item("egg_yak_prince",new Egg(LegacyCreature.YakPrince::new));
        Content.item("egg_mavis",new Egg(LegacyCreature.Mavis::new));
        Content.item("egg_moose_big",new Egg(LegacyCreature.MooseBig::new));
        Content.item("egg_skull_boss",new Egg(LegacyCreature.SkullBoss::new));
        Content.item("egg_iron_will",new Egg(LegacyCreature.IronWill::new));
        Content.item("egg_tough_guy",new Egg(LegacyCreature.ToughGuy::new));
        Content.item("egg_darkness",new Egg(LegacyCreature.Darkness::new));
        Content.item("egg_skull",new Egg(LegacyCreature.Skull::new));
        Content.item("egg_dash_cloud",new Egg(LegacyCreature.DashCloud::new));
        Content.item("egg_robot_sombra",new Egg(LegacyCreature.RobotSombra::new));
        Content.item("egg_twilicorn_magic",new Egg(LegacyCreature.TwilicornMagic::new));

    }
    private static final class Egg extends Item {
        private final Function<World,LegacyCreature> factory;
        Egg(Function<World,LegacyCreature> factory) { this.factory=factory; setMaxStackSize(64); }
        @Override public EnumActionResult onItemUse(EntityPlayer player,World world,BlockPos pos,EnumHand hand,EnumFacing facing,float x,float y,float z) {
            BlockPos target=pos.offset(facing); ItemStack stack=player.getHeldItem(hand);
            if(!player.canPlayerEdit(target,facing,stack)) return EnumActionResult.FAIL;
            if(world.isRemote) return EnumActionResult.SUCCESS;
            LegacyCreature creature=factory.apply(world);
            creature.setLocationAndAngles(target.getX()+.5,target.getY(),target.getZ()+.5,player.rotationYaw,0);
            if(!world.checkNoEntityCollision(creature.getEntityBoundingBox()) || !world.getCollisionBoxes(creature,creature.getEntityBoundingBox()).isEmpty()) return EnumActionResult.FAIL;
            creature.onInitialSpawn(world.getDifficultyForLocation(target),null);
            if (stack.hasDisplayName()) creature.setCustomNameTag(stack.getDisplayName());
            if(!world.spawnEntity(creature)) return EnumActionResult.FAIL;
            if(!player.capabilities.isCreativeMode) stack.shrink(1);
            return EnumActionResult.SUCCESS;
        }
    }
}
