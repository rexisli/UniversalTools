package com.rexisli.universaltools;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = Tags.MOD_ID)
@Config.LangKey("universaltools.config.title")
public class ModConfig {

    @Config.Comment("Dimension ID for the custom flat dimension. Set to -1 for auto-detection.")
    @Config.Name("Dimension ID")
    @Config.RequiresMcRestart
    public static int dimensionId = -1;

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID)
    public static class Handler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(Tags.MOD_ID)) {
                ConfigManager.sync(Tags.MOD_ID, Config.Type.INSTANCE);
            }
        }
    }
}
