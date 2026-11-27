package com.lord.mythical_creatures_port.client;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import com.lord.mythical_creatures_port.entity.LegacyCreature;
import net.minecraft.client.model.ModelPig;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

final class CreatureRenderer extends RenderLiving<LegacyCreature> {
    private final ResourceLocation texture;
    private final LegacyCreature.Kind kind;
    private CreatureRenderer(RenderManager manager,LegacyCreature.Kind kind,OriginalCreatureModel model) {
        super(manager,model==null ? new ModelPig() : model,kind.width*.4F);
        this.kind=kind;
        texture=model==null ? new ResourceLocation("textures/entity/pig/pig.png") : new ResourceLocation(MythicalCreaturesPort.MOD_ID,"textures/mobs/"+kind.texture+".png");
    }
    private CreatureRenderer(RenderManager manager,LegacyCreature.Kind kind) { this(manager,kind,OriginalCreatureModel.load(kind)); }
    @Override protected ResourceLocation getEntityTexture(LegacyCreature creature) { return texture; }
    @Override protected void preRenderCallback(LegacyCreature creature,float partialTickTime) { GlStateManager.scale(kind.renderScale,kind.renderScale,kind.renderScale); }
    static void register() {
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Bear.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.BEAR));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Moose.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.MOOSE));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Buffalo.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.BUFFALO));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Rhinoceros.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.RHINOCEROS));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.TimberWolf.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.TIMBER_WOLF));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Centipede.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.CENTIPEDE));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.DemonSpider.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.DEMON_SPIDER));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.ArcticScorpion.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.ARCTIC_SCORPION));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Cockatrice.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.COCKATRICE));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Manticore.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.MANTICORE));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Cragadile.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.CRAGADILE));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.RainbowCentipede.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.RAINBOW_CENTIPEDE));
    
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Hydra.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.HYDRA));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.FlameDragon.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.FLAME_DRAGON));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Phoenix.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.PHOENIX));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Crabzilla.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.CRABZILLA));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Leviathan.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.LEVIATHAN));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Windigo.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.WINDIGO));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Parasprite.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.PARASPRITE));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Spikezilla.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.SPIKEZILLA));
    
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.UrsaMajor.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.URSA_MAJOR));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.KingBowser.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.KING_BOWSER));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.TwilightSparkle.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.TWILIGHT_SPARKLE));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.RainbowDash.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.RAINBOW_DASH));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.AppleJack.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.APPLEJACK));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.ThunderHooves.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.THUNDER_HOOVES));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.YakPrince.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.YAK_PRINCE));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Mavis.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.MAVIS));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.MooseBig.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.MOOSE_BIG));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.SkullBoss.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.SKULL_BOSS));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.IronWill.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.IRON_WILL));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.ToughGuy.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.TOUGH_GUY));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Darkness.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.DARKNESS));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.Skull.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.SKULL));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.DashCloud.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.DASH_CLOUD));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.RobotSombra.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.ROBOT_SOMBRA));
        RenderingRegistry.registerEntityRenderingHandler(LegacyCreature.TwilicornMagic.class, manager -> new CreatureRenderer(manager,LegacyCreature.Kind.TWILICORN_MAGIC));
    }
}
