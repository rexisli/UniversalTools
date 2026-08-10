package com.rexisli.universaltools.network;

import com.rexisli.universaltools.Tags;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class PacketHandler {

    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);

    private static int discriminator = 0;

    private static int nextId() {
        return discriminator++;
    }

    /** 所有网络包统一在此注册 */
    public static void init() {
        INSTANCE.registerMessage(PacketUpdateDimension.Handler.class, PacketUpdateDimension.class, nextId(), Side.SERVER);
        INSTANCE.registerMessage(PacketUpdateDimension.Handler.class, PacketUpdateDimension.class, nextId(), Side.CLIENT);
        INSTANCE.registerMessage(PacketBreakBlock.Handler.class, PacketBreakBlock.class, nextId(), Side.SERVER);
        INSTANCE.registerMessage(PacketUpdateOmniCore.Handler.class, PacketUpdateOmniCore.class, nextId(), Side.SERVER);
    }

    public static void sendToServer(IMessage message) {
        INSTANCE.sendToServer(message);
    }

    public static void sendToAll(IMessage message) {
        INSTANCE.sendToAll(message);
    }

    public static void sendToPlayer(IMessage message, EntityPlayerMP player) {
        INSTANCE.sendTo(message, player);
    }
}
