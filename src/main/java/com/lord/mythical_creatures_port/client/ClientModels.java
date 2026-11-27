package com.lord.mythical_creatures_port.client;

import com.lord.mythical_creatures_port.MythicalCreaturesPort;
import com.lord.mythical_creatures_port.init.Content;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = MythicalCreaturesPort.MOD_ID, value = Side.CLIENT)
public final class ClientModels {
    public static void registerEntityRenderers() {
        CreatureRenderer.register();
        net.minecraftforge.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(com.lord.mythical_creatures_port.entity.MagicShot.class, MagicShotRenderer::new);
    }
    @SubscribeEvent public static void registerModels(ModelRegistryEvent event) {
        WeaponRenderers.register();
        for (Item item : Content.ITEMS.values()) {
            ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }
}
