package com.rexisli.universaltools.handler;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.item.ItemOmniCore;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 神核"存入":只收集神核引起的掉落物(玩家用神核破坏方块、剪羊毛等),
 * 其他来源(自然生成、其他玩家、机器产出等)一律不吸入。
 * 归属判定:神核引起掉落时(BreakEvent/剪刀拦截/自定义破坏/剪羊毛)记录产生位置,
 * 之后在该位置生成的掉落物被打上归属标记;吸入优先给产生该掉落物的玩家。
 * 吸收与窗口同步模仿原版拾取流程:
 * - addItemStackToInventory 数量守恒(部分放入时剩余保留在掉落物上,不刷不丢)
 * - detectAndSendChanges 即时同步窗口,客户端立即显示
 * 仅服务端生效。
 */
@Mod.EventBusSubscriber(modid = Tags.MOD_ID)
public class MagnetHandler {

    /** 掉落物归属标记(实体 NBT,持久化,重载/跨维度仍有效) */
    private static final String MARK_TAG = "OmniCoreDrop";
    /** 破坏位置记录有效期(tick):掉落物与记录同一 tick 生成,5 tick 绰绰有余 */
    private static final int MARK_TICKS = 5;
    /** 掉落物与记录位置的最大匹配距离(平方,含 0.5 生成偏移与剪羊毛 1.0 抬升) */
    private static final double MARK_RANGE_SQ = 4.0D;

    /** 最近的神核破坏记录:维度 + 位置 + 归属玩家,到期自动清除 */
    private static final List<MarkEntry> DROP_ORIGINS = new ArrayList<>();

    private static class MarkEntry {
        final int dimension;
        final BlockPos pos;
        final UUID playerId;
        final long expiryTick;

        MarkEntry(int dimension, BlockPos pos, UUID playerId, long expiryTick) {
            this.dimension = dimension;
            this.pos = pos;
            this.playerId = playerId;
            this.expiryTick = expiryTick;
        }
    }

    /** 记录一次神核引起的掉落产生位置,掉落物将在同一 tick 于附近生成 */
    public static void recordDropOrigin(World world, BlockPos pos, EntityPlayer player) {
        if (world.isRemote) return;
        prune(world.getTotalWorldTime());
        DROP_ORIGINS.add(new MarkEntry(world.provider.getDimension(), pos, player.getUniqueID(),
                world.getTotalWorldTime() + MARK_TICKS));
    }

    /**
     * 神核玩家破坏方块时记录位置(BreakEvent 先于掉落与 onBlockStartBreak 触发,
     * 原版掉落和 IC2 等自定义掉落逻辑都会被覆盖)
     */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        EntityPlayer player = event.getPlayer();
        if (player == null || player.world.isRemote) return;
        ItemStack held = player.getHeldItemMainhand();
        if (held.isEmpty() || !(held.getItem() instanceof ItemOmniCore)) return;
        recordDropOrigin(event.getWorld(), event.getPos(), player);
    }

    @SubscribeEvent
    public static void onItemEntityJoin(EntityJoinWorldEvent event) {
        if (event.getWorld().isRemote) return;
        if (!(event.getEntity() instanceof EntityItem)) return;

        EntityItem item = (EntityItem) event.getEntity();
        if (item.isDead) return;
        if (item.getThrower() != null) return;   // 玩家主动扔出的物品不吸入

        // 归属标记:实体 NBT 已有则直接用,否则与最近的神核破坏位置匹配
        String tag = item.getEntityData().getString(MARK_TAG);
        if (tag.isEmpty()) {
            UUID origin = matchDropOrigin(event.getWorld(), item);
            if (origin != null) {
                item.getEntityData().setString(MARK_TAG, origin.toString());
                tag = origin.toString();
            }
        }
        if (tag.isEmpty()) return;   // 非神核引起的掉落物不吸入

        ItemStack stack = item.getItem();
        if (stack.isEmpty()) return;

        // 优先存入产生该掉落物的玩家,其次任意开启"存入"的神核持有者
        EntityPlayer causer = findPlayer(event.getWorld(), UUID.fromString(tag));
        if (causer != null && canAbsorb(causer)) {
            absorb(causer, item);
            return;
        }
        for (EntityPlayer player : event.getWorld().playerEntities) {
            if (player.isDead) continue;
            if (canAbsorb(player)) {
                absorb(player, item);
                return;
            }
        }
    }

    private static boolean canAbsorb(EntityPlayer player) {
        ItemStack held = player.getHeldItemMainhand();
        return !held.isEmpty() && held.getItem() instanceof ItemOmniCore && OmniCoreHelper.isMagnetEnabled(held);
    }

    private static void absorb(EntityPlayer player, EntityItem item) {
        if (player.inventory.addItemStackToInventory(item.getItem())) {
            player.openContainer.detectAndSendChanges();
            item.setDead();
        }
    }

    /** 匹配最近的神核破坏记录,命中则返回归属玩家 UUID */
    private static UUID matchDropOrigin(World world, EntityItem item) {
        long now = world.getTotalWorldTime();
        prune(now);
        int dimension = world.provider.getDimension();
        for (MarkEntry entry : DROP_ORIGINS) {
            if (entry.dimension == dimension && now < entry.expiryTick
                    && entry.pos.distanceSq(item.posX, item.posY, item.posZ) <= MARK_RANGE_SQ) {
                return entry.playerId;
            }
        }
        return null;
    }

    private static void prune(long now) {
        DROP_ORIGINS.removeIf(entry -> entry.expiryTick <= now);
    }

    private static EntityPlayer findPlayer(World world, UUID uuid) {
        for (EntityPlayer player : world.playerEntities) {
            if (player.getUniqueID().equals(uuid)) return player;
        }
        return null;
    }
}
