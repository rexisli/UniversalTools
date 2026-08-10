package com.rexisli.universaltools.handler;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.item.ItemOmniCore;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.UUID;

/**
 * 背包中所有 OmniCore 的护甲值叠加为玩家护甲属性。
 * 每 10 tick(0.5 秒)重算一次,值不变时跳过属性修改器操作,避免每 tick 属性同步。
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class ArmorTickHandler {

    private static final UUID ARMOR_UUID = UUID.fromString("A1B2C3D4-E5F6-7890-ABCD-EF1234567890");
    private static final String ARMOR_NAME = "OmniCoreArmor";
    private static final int INTERVAL = 10;

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.world.isRemote) return;
        if (event.player.ticksExisted % INTERVAL != 0) return;

        float totalArmor = 0;
        for (int i = 0; i < event.player.inventory.getSizeInventory(); i++) {
            ItemStack stack = event.player.inventory.getStackInSlot(i);
            if (stack.getItem() instanceof ItemOmniCore) {
                totalArmor += OmniCoreHelper.getArmor(stack);
            }
        }

        IAttributeInstance attr = event.player.getEntityAttribute(SharedMonsterAttributes.ARMOR);
        if (attr == null) return;

        AttributeModifier existing = attr.getModifier(ARMOR_UUID);
        float applied = existing == null ? 0 : (float) existing.getAmount();
        if (Math.abs(applied - totalArmor) < 0.001f) return;   // 值未变化,跳过

        if (existing != null) attr.removeModifier(existing);
        if (totalArmor > 0) {
            attr.applyModifier(new AttributeModifier(ARMOR_UUID, ARMOR_NAME, totalArmor, 0));
        }
    }
}
