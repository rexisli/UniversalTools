package com.rexisli.universaltools.handler;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.item.ItemOmniCore;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * 神核"死亡不掉落":掉落时拦截存入玩家持久 NBT,重生时归还。
 * 仅在服务端生效。
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class OmniCoreHandler {

    private static final String KEEP_TAG = "OmniCoreKeep";

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDrops(LivingDropsEvent event) {
        if (!(event.getEntityLiving() instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        if (player.world.isRemote) return;

        java.util.Iterator<EntityItem> it = event.getDrops().iterator();
        while (it.hasNext()) {
            EntityItem ei = it.next();
            ItemStack stack = ei.getItem();
            if (stack.getItem() instanceof ItemOmniCore && OmniCoreHelper.isKeepOnDeath(stack)) {
                it.remove();
                NBTTagCompound data = player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
                data.setTag(KEEP_TAG, stack.serializeNBT());
                player.getEntityData().setTag(EntityPlayer.PERSISTED_NBT_TAG, data);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        EntityPlayer player = event.getEntityPlayer();
        NBTTagCompound data = player.getEntityData().getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        if (data.hasKey(KEEP_TAG)) {
            ItemStack stack = new ItemStack(data.getCompoundTag(KEEP_TAG));
            if (!stack.isEmpty() && stack.getItem() instanceof ItemOmniCore) {
                if (!player.inventory.addItemStackToInventory(stack)) {
                    player.dropItem(stack, false);
                }
            }
            data.removeTag(KEEP_TAG);
        }
    }
}
