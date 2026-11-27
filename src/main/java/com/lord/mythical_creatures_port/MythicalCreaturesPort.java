package com.lord.mythical_creatures_port;

import com.electrifiedded.archaiclib.original.OriginalModAssets;
import com.lord.mythical_creatures_port.world.OreGeneration;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
    modid = MythicalCreaturesPort.MOD_ID,
    name = "@{MOD_NAME}",
    version = "@{MOD_VERSION}",
    dependencies = "required-after:archaiclib@[1.37.0,)"
)
public class MythicalCreaturesPort {

    public static final String MOD_ID = "mythical_creatures_port";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public MythicalCreaturesPort() {
        OriginalModAssets.mapDomain(MOD_ID, "kingbowsermod");
        try {
            OriginalModAssets.class.getMethod("hide", String.class, String.class).invoke(null, MOD_ID, "sounds.json");
        } catch (ReflectiveOperationException ex) {
            LOGGER.warn("ArchaicLib does not expose the legacy sound exclusion API; duplicate sound warnings may remain.", ex);
        }
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        OriginalModAssets.require(
            MOD_ID,
            "MLPMod",
            "MythicalC v1.2.7 (Minecraft 1.7.10)",
            "https://www.curseforge.com/minecraft/mc-mods/mlp-mythical-creatures",
            "kingbowsermod"
        );
        com.lord.mythical_creatures_port.config.PortConfig.load(event.getSuggestedConfigurationFile());
        com.lord.mythical_creatures_port.entity.AttributeLimits.initialize();
        com.lord.mythical_creatures_port.entity.MagicShot.register(this);
        com.lord.mythical_creatures_port.entity.LegacyCreature.register(this);
        com.lord.mythical_creatures_port.world.CreatureSpawns.register();
        if (event.getSide().isClient()) com.lord.mythical_creatures_port.client.ClientModels.registerEntityRenderers();
        GameRegistry.registerWorldGenerator(new OreGeneration(), 10);
    }
}
