package com.rexisli.universaltools.world;

import com.rexisli.universaltools.ModDimensions;
import net.minecraft.entity.Entity;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

public class SimpleTeleporter extends Teleporter {

    public SimpleTeleporter(WorldServer world) {
        super(world);
    }

    @Override
    public void placeInPortal(Entity entity, float rotationYaw) {
        entity.setLocationAndAngles(ModDimensions.SPAWN_X, ModDimensions.SPAWN_Y, ModDimensions.SPAWN_Z,
                entity.rotationYaw, entity.rotationPitch);
    }

    @Override
    public boolean placeInExistingPortal(Entity entity, float rotationYaw) {
        entity.setLocationAndAngles(ModDimensions.SPAWN_X, ModDimensions.SPAWN_Y, ModDimensions.SPAWN_Z,
                entity.rotationYaw, entity.rotationPitch);
        return true;
    }

    @Override
    public boolean makePortal(Entity entity) {
        return true;
    }
}
