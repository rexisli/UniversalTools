package com.rexisli.universaltools;

public class DimensionState {

    private static boolean timeLocked = false;
    private static long lockedTime = 6000;
    private static boolean weatherLocked = false;
    private static boolean forceRaining = false;
    private static boolean forceThundering = false;

    public static boolean isTimeLocked() {
        return timeLocked;
    }

    public static void setTimeLocked(boolean locked) {
        timeLocked = locked;
    }

    public static long getLockedTime() {
        return lockedTime;
    }

    public static void setLockedTime(long time) {
        lockedTime = time;
    }

    public static boolean isWeatherLocked() {
        return weatherLocked;
    }

    public static void setWeatherLocked(boolean locked) {
        weatherLocked = locked;
    }

    public static boolean isForceRaining() {
        return forceRaining;
    }

    public static void setForceRaining(boolean raining) {
        forceRaining = raining;
    }

    public static boolean isForceThundering() {
        return forceThundering;
    }

    public static void setForceThundering(boolean thundering) {
        forceThundering = thundering;
    }
}
