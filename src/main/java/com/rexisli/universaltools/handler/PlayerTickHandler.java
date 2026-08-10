package com.rexisli.universaltools.handler;

import com.rexisli.universaltools.ModDimensions;
import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.TeleportCache;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * 自定义维度内玩家处理:无限夜视(节流补发)+ 登出时清理传送缓存。
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class PlayerTickHandler {

    private static final int NIGHT_VISION_DURATION = 400;   // 补发 20 秒
    private static final int REFRESH_THRESHOLD = 200;       // 剩余不足 10 秒时补发,保持夜视始终 ≥ 10 秒

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player.world.isRemote) return;
        if (event.player.dimension != ModDimensions.dimensionId) return;

        PotionEffect effect = event.player.getActivePotionEffect(MobEffects.NIGHT_VISION);
        if (effect == null || effect.getDuration() <= REFRESH_THRESHOLD) {
            event.player.addPotionEffect(
                    new PotionEffect(MobEffects.NIGHT_VISION, NIGHT_VISION_DURATION, 0, true, false));
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        TeleportCache.remove(event.player.getUniqueID());
    }
}
