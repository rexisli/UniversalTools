package com.rexisli.universaltools.network;

import com.rexisli.universaltools.DimensionState;
import com.rexisli.universaltools.ModDimensions;
import com.rexisli.universaltools.TeleportCache;
import com.rexisli.universaltools.UniversalToolsMod;
import com.rexisli.universaltools.handler.WorldTickHandler;
import com.rexisli.universaltools.world.SimpleTeleporter;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketUpdateDimension implements IMessage {

    public enum Action {
        LOCK_TIME,
        UNLOCK_TIME,
        LOCK_WEATHER,
        UNLOCK_WEATHER,
        TELEPORT,
        REQUEST,
        SYNC_STATE
    }

    private Action action;
    private long value;

    public PacketUpdateDimension() {
    }

    public PacketUpdateDimension(Action action) {
        this.action = action;
        this.value = 0;
    }

    public PacketUpdateDimension(Action action, long value) {
        this.action = action;
        this.value = value;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        int ordinal = buf.readByte();
        Action[] actions = Action.values();
        action = ordinal >= 0 && ordinal < actions.length ? actions[ordinal] : null;
        value = buf.readLong();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(action.ordinal());
        buf.writeLong(value);
    }

    public static class Handler implements IMessageHandler<PacketUpdateDimension, IMessage> {

        @Override
        public IMessage onMessage(PacketUpdateDimension message, MessageContext ctx) {
            if (message.action == null) return null;   // 非法枚举直接丢弃
            if (ctx.side.isServer()) {
                handleServer(message, ctx);
            } else {
                handleClient(message, ctx);
            }
            return null;
        }

        private void handleServer(PacketUpdateDimension msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            MinecraftServer server = player.getServer();

            server.addScheduledTask(() -> {
                WorldServer dimWorld = DimensionManager.getWorld(ModDimensions.dimensionId);
                switch (msg.action) {
                    case LOCK_TIME:
                        // 锁定当前世界时间并冻结昼夜循环
                        DimensionState.setTimeLocked(true);
                        DimensionState.setLockedTime(player.world.getWorldTime());
                        if (dimWorld != null) {
                            dimWorld.getGameRules().setOrCreateGameRule("doDaylightCycle", "false");
                            dimWorld.setWorldTime(DimensionState.getLockedTime());
                        }
                        PacketHandler.sendToAll(buildStatePacket());
                        return;
                    case UNLOCK_TIME:
                        DimensionState.setTimeLocked(false);
                        if (dimWorld != null) {
                            dimWorld.getGameRules().setOrCreateGameRule("doDaylightCycle", "true");
                        }
                        PacketHandler.sendToAll(buildStatePacket());
                        return;
                    case LOCK_WEATHER:
                        // 锁定当前天气(与锁定时间"锁定当前"语义一致)
                        DimensionState.setWeatherLocked(true);
                        if (dimWorld != null) {
                            DimensionState.setForceRaining(dimWorld.getWorldInfo().isRaining());
                            DimensionState.setForceThundering(dimWorld.getWorldInfo().isThundering());
                            WorldTickHandler.applyLockedWeather(dimWorld);
                        }
                        PacketHandler.sendToAll(buildStatePacket());
                        return;
                    case UNLOCK_WEATHER:
                        DimensionState.setWeatherLocked(false);
                        DimensionState.setForceRaining(false);
                        DimensionState.setForceThundering(false);
                        if (dimWorld != null) WorldTickHandler.restoreNaturalWeather(dimWorld);
                        PacketHandler.sendToAll(buildStatePacket());
                        return;
                    case TELEPORT:
                        if (player.dimension == ModDimensions.dimensionId) {
                            returnPlayer(player, server);
                        } else {
                            teleportPlayer(player, server);
                        }
                        return;
                    case REQUEST:
                        PacketHandler.sendToPlayer(buildStatePacket(), player);
                        return;
                }
            });
        }

        private void handleClient(PacketUpdateDimension msg, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                if (msg.action == Action.SYNC_STATE) {
                    DimensionState.setTimeLocked((msg.value & 1) != 0);
                    DimensionState.setWeatherLocked((msg.value & 2) != 0);
                    DimensionState.setForceRaining((msg.value & 4) != 0);
                    DimensionState.setForceThundering((msg.value & 8) != 0);
                    DimensionState.setLockedTime(msg.value >> 4);
                }
            });
        }

        /** SYNC_STATE 打包:low 4 位为状态标志,高位为锁定时间 */
        private PacketUpdateDimension buildStatePacket() {
            long packed = (DimensionState.getLockedTime() << 4)
                    | (DimensionState.isForceThundering() ? 8 : 0)
                    | (DimensionState.isForceRaining() ? 4 : 0)
                    | (DimensionState.isWeatherLocked() ? 2 : 0)
                    | (DimensionState.isTimeLocked() ? 1 : 0);
            return new PacketUpdateDimension(Action.SYNC_STATE, packed);
        }

        private void teleportPlayer(EntityPlayerMP player, MinecraftServer server) {
            TeleportCache.save(player.getUniqueID(),
                    new TeleportCache.Location(player.dimension,
                            player.posX, player.posY, player.posZ,
                            player.rotationYaw, player.rotationPitch));

            WorldServer targetWorld = DimensionManager.getWorld(ModDimensions.dimensionId);
            if (targetWorld == null) {
                try {
                    DimensionManager.initDimension(ModDimensions.dimensionId);
                    targetWorld = DimensionManager.getWorld(ModDimensions.dimensionId);
                } catch (Exception e) {
                    UniversalToolsMod.LOGGER.error("Failed to init dimension", e);
                }
            }
            if (targetWorld == null) {
                UniversalToolsMod.LOGGER.error("Cannot teleport: dimension not loaded");
                return;
            }

            targetWorld.getChunkProvider().provideChunk(0, 0);
            targetWorld.getChunkProvider().provideChunk(0, 1);
            targetWorld.getChunkProvider().provideChunk(1, 0);
            targetWorld.getChunkProvider().provideChunk(1, 1);

            UniversalToolsMod.LOGGER.info("Teleporting {} to flat dimension", player.getName());

            server.getPlayerList().transferPlayerToDimension(
                    player, ModDimensions.dimensionId, new SimpleTeleporter(targetWorld));
            player.connection.setPlayerLocation(
                    ModDimensions.SPAWN_X, ModDimensions.SPAWN_Y, ModDimensions.SPAWN_Z,
                    player.rotationYaw, player.rotationPitch);
        }

        private void returnPlayer(EntityPlayerMP player, MinecraftServer server) {
            TeleportCache.Location loc = TeleportCache.get(player.getUniqueID());
            if (loc == null) {
                UniversalToolsMod.LOGGER.info("No saved location for {}, returning to overworld spawn", player.getName());
                transferToOverworldSpawn(player, server);
                return;
            }

            WorldServer targetWorld = server.getWorld(loc.dimension);
            if (targetWorld == null) {
                UniversalToolsMod.LOGGER.warn("Dimension {} not loaded, falling back to overworld", loc.dimension);
                loc = null;
                transferToOverworldSpawn(player, server);
                return;
            }

            UniversalToolsMod.LOGGER.info("Returning {} to dimension {}", player.getName(), loc.dimension);

            server.getPlayerList().transferPlayerToDimension(
                    player, loc.dimension, new SimpleTeleporter(targetWorld));
            player.connection.setPlayerLocation(loc.x, loc.y, loc.z, loc.yaw, loc.pitch);

            TeleportCache.remove(player.getUniqueID());
        }

        private void transferToOverworldSpawn(EntityPlayerMP player, MinecraftServer server) {
            WorldServer overworld = server.getWorld(0);
            if (overworld == null) {
                UniversalToolsMod.LOGGER.error("Overworld not loaded, cannot teleport player {}", player.getName());
                return;
            }
            server.getPlayerList().transferPlayerToDimension(player, 0, new SimpleTeleporter(overworld));
            BlockPos spawn = overworld.getSpawnPoint();
            player.connection.setPlayerLocation(
                    spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                    player.rotationYaw, player.rotationPitch);
        }
    }
}
