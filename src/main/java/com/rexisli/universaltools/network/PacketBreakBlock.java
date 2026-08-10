package com.rexisli.universaltools.network;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.handler.MagnetHandler;
import com.rexisli.universaltools.item.ItemOmniCore;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketBreakBlock implements IMessage {

    /** 服务端最大允许破坏距离(玩家交互距离 4.5,留余量) */
    private static final double MAX_BREAK_DISTANCE = 6.0;

    private BlockPos pos;

    public PacketBreakBlock() {}

    public PacketBreakBlock(BlockPos pos) {
        this.pos = pos;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        pos = BlockPos.fromLong(buf.readLong());
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(pos.toLong());
    }

    public static class Handler implements IMessageHandler<PacketBreakBlock, IMessage> {
        @Override
        public IMessage onMessage(PacketBreakBlock msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServer().addScheduledTask(() -> {
                if (msg.pos == null) return;

                ItemStack held = player.getHeldItemMainhand();
                if (held.isEmpty() || !(held.getItem() instanceof ItemOmniCore)) return;
                // 与客户端模拟一致:秒破模式(dig=0)或挖掘类能力(斧/锹)
                if (OmniCoreHelper.getDigSpeed(held) != 0 && !OmniCoreHelper.hasMiningAbility(held)) return;

                // 距离校验:防止伪造坐标破坏远处方块
                if (player.getDistanceSq(
                        msg.pos.getX() + 0.5, msg.pos.getY() + 0.5, msg.pos.getZ() + 0.5)
                        > MAX_BREAK_DISTANCE * MAX_BREAK_DISTANCE) return;

                // 仅处理不可破坏方块(硬度 < 0);普通方块由原版挖掘系统处理
                if (!player.world.isBlockLoaded(msg.pos)) return;
                IBlockState state = player.world.getBlockState(msg.pos);
                if (state.getBlockHardness(player.world, msg.pos) >= 0) return;

                // destroyBlock 不走 BreakEvent,手动记录掉落来源,供"存入"收集
                MagnetHandler.recordDropOrigin(player.world, msg.pos, player);
                player.world.destroyBlock(msg.pos, true);
            });
            return null;
        }
    }
}
