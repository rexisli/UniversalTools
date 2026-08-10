package com.rexisli.universaltools.handler;

import com.rexisli.universaltools.DimensionState;
import com.rexisli.universaltools.ModDimensions;
import com.rexisli.universaltools.Tags;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * 自定义维度的世界 tick 处理:执行时间锁与天气锁。
 * 采用"状态不匹配才写入"的检查式逻辑,锁定期间几乎零开销。
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class WorldTickHandler {

    private static final int WEATHER_CHECK_INTERVAL = 5;

    private static int tickCounter = 0;

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.world.isRemote) return;
        if (!(event.world instanceof WorldServer)) return;

        WorldServer world = (WorldServer) event.world;
        if (world.provider.getDimension() != ModDimensions.dimensionId) return;

        // 时间锁:锁定目标时间由 LOCK_TIME 写入 doDaylightCycle=false 冻结。
        // 此处兜底:若其他模组恢复昼夜循环,把时间拉回锁定值。
        if (DimensionState.isTimeLocked() && world.getWorldTime() != DimensionState.getLockedTime()) {
            world.setWorldTime(DimensionState.getLockedTime());
        }

        if (!DimensionState.isWeatherLocked()) return;
        if (++tickCounter % WEATHER_CHECK_INTERVAL != 0) return;

        WorldInfo info = world.getWorldInfo();
        boolean targetRain = DimensionState.isForceRaining();
        boolean targetThunder = DimensionState.isForceThundering();
        if (info.isRaining() != targetRain || info.isThundering() != targetThunder) {
            applyLockedWeather(world);
        }
    }

    /** 按当前 force 状态写入锁定天气(与网络层的天气设置共用) */
    public static void applyLockedWeather(WorldServer world) {
        WorldInfo info = world.getWorldInfo();
        boolean raining = DimensionState.isForceRaining();
        boolean thundering = DimensionState.isForceThundering();
        info.setRaining(raining);
        info.setThundering(thundering);
        info.setRainTime(raining ? 24000 : 0);
        info.setThunderTime(thundering ? 12000 : 0);
        info.setCleanWeatherTime(raining ? 0 : Integer.MAX_VALUE);
    }

    /** 解除天气锁:恢复原版自然天气循环 */
    public static void restoreNaturalWeather(WorldServer world) {
        WorldInfo info = world.getWorldInfo();
        info.setRaining(false);
        info.setThundering(false);
        info.setRainTime(0);
        info.setThunderTime(0);
        info.setCleanWeatherTime(12000);
    }
}
