package com.rexisli.universaltools.proxy;

import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.init.ModKeys;
import com.rexisli.universaltools.item.ItemOmniCore;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit(FMLPreInitializationEvent event) {
        super.preInit(event);
        ModelLoader.setCustomModelResourceLocation(
                com.rexisli.universaltools.init.ModItems.OMNICORE, 0,
                new ModelResourceLocation(Tags.MOD_ID + ":omncore", "inventory"));
    }

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.registerKeyBinding(ModKeys.openPanelKey);
    }

    @Override
    public void postInit(FMLPostInitializationEvent event) {
        super.postInit(event);
    }
}
