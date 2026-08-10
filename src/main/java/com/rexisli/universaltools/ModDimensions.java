package com.rexisli.universaltools;

import com.rexisli.universaltools.world.WorldProviderVoid;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DimensionType;
import net.minecraftforge.common.DimensionManager;

public class ModDimensions {

    /** 自定义维度出生点(统一常量,避免多处硬编码) */
    public static final BlockPos SPAWN_POS = new BlockPos(0, 71, 0);
    public static final double SPAWN_X = 0.5;
    public static final double SPAWN_Y = 71;
    public static final double SPAWN_Z = 0.5;

    public static int dimensionId;
    public static DimensionType dimensionType;

    public static void init() {
        if (ModConfig.dimensionId != -1 && !DimensionManager.isDimensionRegistered(ModConfig.dimensionId)) {
            dimensionId = ModConfig.dimensionId;
        } else {
            dimensionId = findFreeDimensionId();
        }

        if (dimensionId < 0) {
            UniversalToolsMod.LOGGER.error("No free dimension ID found, custom dimension disabled");
            return;
        }

        dimensionType = DimensionType.register(Tags.MOD_ID + "_flat", "_flat", dimensionId, WorldProviderVoid.class, false);
        DimensionManager.registerDimension(dimensionId, dimensionType);

        UniversalToolsMod.LOGGER.info("Registered dimension with ID: {}", dimensionId);
    }

    private static int findFreeDimensionId() {
        for (int id = 100; id <= 5000; id++) {
            if (!DimensionManager.isDimensionRegistered(id)) return id;
        }
        for (int id = 2; id < 100; id++) {
            if (!DimensionManager.isDimensionRegistered(id)) return id;
        }
        return -1;
    }
}
