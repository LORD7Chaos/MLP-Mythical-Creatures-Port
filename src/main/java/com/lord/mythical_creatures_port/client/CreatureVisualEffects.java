package com.lord.mythical_creatures_port.client;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

final class CreatureVisualEffects {
    private boolean active, blendWasEnabled;
    private int srcRgb, dstRgb, srcAlpha, dstAlpha;
    private float lightX, lightY;

    void begin() {
        if (active) return;
        blendWasEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
        srcRgb = GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB);
        dstRgb = GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        srcAlpha = GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA);
        dstAlpha = GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        lightX = OpenGlHelper.lastBrightnessX;
        lightY = OpenGlHelper.lastBrightnessY;
        active = true;
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770,771,1,0);
    }

    void color(float r, float g, float b, float a) {
        if (active) GlStateManager.color(r,g,b,a);
    }

    void light(float x, float y) {
        if (active) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,
            Math.max(0,Math.min(240,x)),Math.max(0,Math.min(240,y)));
    }

    void end() {
        if (!active) return;
        active = false;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,lightX,lightY);
        GlStateManager.color(1,1,1,1);
        GlStateManager.tryBlendFuncSeparate(srcRgb,dstRgb,srcAlpha,dstAlpha);
        if (blendWasEnabled) GlStateManager.enableBlend(); else GlStateManager.disableBlend();
    }
}
