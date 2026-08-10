package com.rexisli.universaltools.init;

import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.item.ItemOmniCore;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class ModItems {

    public static final ItemOmniCore OMNICORE = new ItemOmniCore();

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(OMNICORE);
    }
}
