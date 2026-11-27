package com.lord.mythical_creatures_port.client;

import com.electrifiedded.archaiclib.v1710.api.client.ArchaicMinecraftForgeClient;
import com.electrifiedded.archaiclib.v1710.api.client.IItemRenderer;
import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import com.lord.mythical_creatures_port.init.Content;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

final class WeaponRenderers {
    private WeaponRenderers() {}
    static void register() {
        register("alicorn_sword",false);
        register("ursa_claws",true);
    }
    private static void register(String id,boolean claw) {
        Item item=Content.ITEMS.get(id);
        if (item==null) return;
        OriginalWeaponModel model=OriginalWeaponModel.load(claw);
        if (model==null) {
            MythicalCreaturesPort.LOGGER.warn("Using the flat item model for {} until the original MythicalC model is available",id);
            return;
        }
        ArchaicMinecraftForgeClient.registerItemRenderer(item,new LegacyWeapon(model,claw));
    }
    private static final class LegacyWeapon implements IItemRenderer {
        private final OriginalWeaponModel model;
        private final boolean claw;
        private final ResourceLocation texture;
        LegacyWeapon(OriginalWeaponModel model,boolean claw) {
            this.model=model; this.claw=claw;
            texture=new ResourceLocation(MythicalCreaturesPort.MOD_ID,"textures/items/"+(claw?"ursaclaws.png":"alicornsword.png"));
        }
        @Override public boolean handleRenderType(ItemStack item,ItemRenderType type) { return type!=ItemRenderType.FIRST_PERSON_MAP; }
        @Override public boolean shouldUseRenderHelper(ItemRenderType type,ItemStack item,ItemRendererHelper helper) { return claw || type != ItemRenderType.INVENTORY; }
        @Override public void renderItem(ItemRenderType type,ItemStack item,Object... data) {
            GlStateManager.pushMatrix();
            try {
                if (!claw && type == ItemRenderType.INVENTORY) {
                    drawIcon();
                    return;
                }
                if (claw) {
                    switch(type) {
                        case EQUIPPED_FIRST_PERSON: GlStateManager.rotate(-20,0,1,0); GlStateManager.rotate(95,0,0,1); pose(.35F,-50,-60,-40); break;
                        case INVENTORY: GlStateManager.rotate(-45,1,0,0); GlStateManager.rotate(95,0,0,1); pose(.02F,-45,-45,60); break;
                        default: GlStateManager.rotate(160,0,180,150); pose(.35F,-30,-10,0); break;
                    }
                } else {
                    switch(type) {
                        case EQUIPPED_FIRST_PERSON: GlStateManager.rotate(50,0,1,0); GlStateManager.rotate(190,1,0,0); GlStateManager.rotate(15,0,0,1); pose(.35F,6,-16,-12); break;
                        case INVENTORY: GlStateManager.rotate(120,1,.05F,0); pose(.1F,3,-15,-2); break;
                        default: GlStateManager.rotate(180,1,.25F,0); pose(.35F,3,-20,-2); break;
                    }
                }
                Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
                GlStateManager.color(1,1,1,1);
                model.draw(1F);
            } finally {
                GlStateManager.color(1,1,1,1);
                GlStateManager.popMatrix();
                Minecraft.getMinecraft().getTextureManager().bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
            }
        }
        private void drawIcon() {
            Minecraft.getMinecraft().getTextureManager().bindTexture(new ResourceLocation(MythicalCreaturesPort.MOD_ID,"textures/items/alicornitem.png"));
            net.minecraft.client.renderer.Tessellator t=net.minecraft.client.renderer.Tessellator.getInstance();
            net.minecraft.client.renderer.BufferBuilder b=t.getBuffer();
            GlStateManager.color(1,1,1,1);
            b.begin(7,net.minecraft.client.renderer.vertex.DefaultVertexFormats.POSITION_TEX);
            b.pos(0,16,0).tex(0,1).endVertex(); b.pos(16,16,0).tex(1,1).endVertex();
            b.pos(16,0,0).tex(1,0).endVertex(); b.pos(0,0,0).tex(0,0).endVertex(); t.draw();
        }
        private void pose(float s,float x,float y,float z) { GlStateManager.scale(s,s,s); GlStateManager.translate(x,y,z); }
    }
}
