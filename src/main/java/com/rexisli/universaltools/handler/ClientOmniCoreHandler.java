package com.rexisli.universaltools.handler;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.item.ItemOmniCore;
import com.rexisli.universaltools.network.PacketBreakBlock;
import com.rexisli.universaltools.network.PacketHandler;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户端挖掘模拟:原版无法破坏硬度 < 0 的方块(基岩/屏障),
 * 此处对不可破坏方块累积模拟进度,进度满后发包由服务端破坏。
 * 可破坏方块(hardness >= 0)交给原版挖掘系统,互不干扰。
 */
@Mod.EventBusSubscriber(value = Side.CLIENT, modid = Tags.MOD_ID)
public class ClientOmniCoreHandler {

    private static final Map<BlockPos, Float> miningProgress = new HashMap<>();
    private static BlockPos lastMiningPos = null;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;

        ItemStack held = mc.player.getHeldItemMainhand();
        if (held.isEmpty() || !(held.getItem() instanceof ItemOmniCore)) { reset(); return; }
        // 秒破模式(dig=0)或开启挖掘类能力(斧/锹)可破坏不可破坏方块
        if (OmniCoreHelper.getDigSpeed(held) != 0 && !OmniCoreHelper.hasMiningAbility(held)) { reset(); return; }
        if (!mc.gameSettings.keyBindAttack.isKeyDown()) { reset(); return; }
        if (mc.objectMouseOver == null || mc.objectMouseOver.typeOfHit != RayTraceResult.Type.BLOCK) { reset(); return; }

        BlockPos pos = mc.objectMouseOver.getBlockPos();
        IBlockState state = mc.world.getBlockState(pos);
        if (state.getBlockHardness(mc.world, pos) >= 0) { reset(); return; }   // 普通方块交给原版系统

        if (!pos.equals(lastMiningPos)) {
            miningProgress.clear();
            lastMiningPos = pos;
        }

        // 进度增量与 getDestroySpeed 的 5/dig 秒/块保持一致;dig = 0 表示瞬破
        float dig = OmniCoreHelper.getDigSpeed(held);
        float increment = dig <= 0 ? 1.0f : dig / 100.0f;
        float progress = miningProgress.getOrDefault(pos, 0f) + increment;
        miningProgress.put(pos, progress);

        if (progress >= 1.0f) {
            PacketHandler.sendToServer(new PacketBreakBlock(pos));
            reset();
        }
    }

    private static void reset() {
        miningProgress.clear();
        lastMiningPos = null;
    }
}
