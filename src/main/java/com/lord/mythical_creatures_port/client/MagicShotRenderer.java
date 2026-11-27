package com.lord.mythical_creatures_port.client;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import com.lord.mythical_creatures_port.entity.MagicShot;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

final class MagicShotRenderer extends Render<MagicShot> {
    MagicShotRenderer(RenderManager manager) { super(manager); shadowSize=0; }
    @Override protected ResourceLocation getEntityTexture(MagicShot entity) {
        String name;
        switch (entity.kind()) {
            case PHOENIX: name="phoenixfeather"; break;
            case APPLE_PROJECTILE: name="apples"; break;
            case MAVIS: name="mavisorb"; break;
            case FIRE: case BOWSER_FIREBALL: case HYDRA_FIREBALL: case HYDRA_HEAVY:
            case DRAGON_FIREBALL: case WINDIGO_HEAVY: case WINDIGO_MAGIC: case SKULL_FIREBALL: name="meteoritem"; break;
            case WINDIGO_POWER: name="windigoitem"; break;
            case RAINBOW: name="lightningcloud"; break;
            default: name="twilightstar"; break;
        }
        return new ResourceLocation(MythicalCreaturesPort.MOD_ID,"textures/items/"+name+".png");
    }
    @Override public void doRender(MagicShot shot,double x,double y,double z,float yaw,float partialTicks) {
        if (shot.kind().name().startsWith("SLASH_")) return;
        float scale;
        switch(shot.kind()) {
            case FIRE: case TWILICORN: case BOSS_TWILIGHT: case BOWSER_FIREBALL: case HYDRA_FIREBALL:
            case HYDRA_HEAVY: case DRAGON_FIREBALL: case WINDIGO_HEAVY: case WINDIGO_MAGIC:
            case TWILIGHT_FIREBALL: case SKULL_FIREBALL: scale=3.5F; break;
            case WINDIGO_POWER: scale=6.5F; break;
            case RAINBOW: scale=2.5F; break;
            default: scale=1F;
        }
        bindEntityTexture(shot);
        GlStateManager.pushMatrix();
        try {
            GlStateManager.translate(x,y,z);
            GlStateManager.rotate(180F-renderManager.playerViewY,0,1,0);
            GlStateManager.rotate(-renderManager.playerViewX,1,0,0);
            if (shot.kind() == MagicShot.Kind.APPLE_PROJECTILE) GlStateManager.rotate(shot.rotationPitch,0,0,1);
            GlStateManager.scale(scale,scale,scale);
            GlStateManager.enableRescaleNormal();
            GlStateManager.enableBlend();
            GlStateManager.tryBlendFuncSeparate(770,771,1,0);
            GlStateManager.color(1,1,1,1);
            Tessellator tessellator=Tessellator.getInstance();
            BufferBuilder b=tessellator.getBuffer();
            b.begin(7,DefaultVertexFormats.POSITION_TEX_NORMAL);
            b.pos(-.5,-.25,0).tex(0,1).normal(0,0,1).endVertex();
            b.pos(.5,-.25,0).tex(1,1).normal(0,0,1).endVertex();
            b.pos(.5,.75,0).tex(1,0).normal(0,0,1).endVertex();
            b.pos(-.5,.75,0).tex(0,0).normal(0,0,1).endVertex();
            tessellator.draw();
        } finally { GlStateManager.disableBlend(); GlStateManager.disableRescaleNormal(); GlStateManager.popMatrix(); }
    }
}
