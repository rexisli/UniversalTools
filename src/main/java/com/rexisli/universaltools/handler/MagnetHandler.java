package com.rexisli.universaltools.handler;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.item.ItemOmniCore;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * 神核"存入":掉落物生成时,有手持开启"存入"的神核的玩家,
 * 直接进入该玩家物品栏(最高效率,无飞行动画,无距离限制)。
 * 吸收与窗口同步模仿原版拾取流程:
 * - addItemStackToInventory 数量守恒(部分放入时剩余保留在掉落物上,不刷不丢)
 * - detectAndSendChanges 即时同步窗口,客户端立即显示
 * 仅服务端生效。
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class MagnetHandler {

    @SubscribeEvent
    public static void onItemEntityJoin(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote) return;
        if (!(event.getEntity() instanceof EntityItem)) return;

        EntityItem item = (EntityItem) event.getEntity();
        if (item.isDead) return;
        if (item.getThrower() != null) return;   // 玩家主动扔出的物品不吸入

        ItemStack stack = item.getItem();
        if (stack.isEmpty()) return;

        for (EntityPlayer player : event.getWorld().playerEntities) {
            if (player.isDead) continue;

            ItemStack held = player.getHeldItemMainhand();
            if (held.isEmpty() || !(held.getItem() instanceof ItemOmniCore)) continue;
            if (!OmniCoreHelper.isMagnetEnabled(held)) continue;

            if (player.inventory.addItemStackToInventory(stack)) {
                player.openContainer.detectAndSendChanges();
                item.setDead();
            }
            break;
        }
    }
}
