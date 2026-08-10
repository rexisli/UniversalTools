package com.rexisli.universaltools.init;

import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.gui.GuiDimensionControl;
import com.rexisli.universaltools.gui.GuiOmniCore;
import com.rexisli.universaltools.item.ItemOmniCore;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Tags.MOD_ID)
public class KeyHandler {

    /**
     * 统一面板键:
     * 主手持神核 -> 神核设置面板(客户端直开,不经过服务端容器,避免空容器残留导致崩溃/同步问题)
     * 否则      -> 维度控制面板(客户端直开)
     */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) return;

        if (ModKeys.openPanelKey.isPressed()) {
            ItemStack held = mc.player.getHeldItemMainhand();
            if (!held.isEmpty() && held.getItem() instanceof ItemOmniCore) {
                mc.displayGuiScreen(new GuiOmniCore(mc.player));
            } else {
                mc.displayGuiScreen(new GuiDimensionControl());
            }
        }
    }
}
