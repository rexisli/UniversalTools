package com.rexisli.universaltools;

import java.util.Map;
import java.util.UUID;

/**
 * 传送前位置缓存:玩家传送进自定义维度时记录来源位置,返回时恢复。
 * 条目在玩家登出/成功返回时清理,避免无界增长。
 */
public class TeleportCache {

    public static class Location {
        public final int dimension;
        public final double x, y, z;
        public final float yaw, pitch;

        public Location(int dim, double x, double y, double z, float yaw, float pitch) {
            this.dimension = dim;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yaw = yaw;
            this.pitch = pitch;
        }
    }

    private static final Map<UUID, Location> cache = new java.util.HashMap<>();

    public static void save(UUID uuid, Location loc) {
        cache.put(uuid, loc);
    }

    public static Location get(UUID uuid) {
        return cache.get(uuid);
    }

    public static void remove(UUID uuid) {
        cache.remove(uuid);
    }
}
