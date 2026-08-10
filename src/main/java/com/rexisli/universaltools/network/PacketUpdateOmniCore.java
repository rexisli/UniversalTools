package com.rexisli.universaltools.network;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.item.ItemOmniCore;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.SPacketSetSlot;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 神核配置同步包:携带全部可配置项(数值/keep/能力/附魔)。
 * 客户端任何配置修改都发完整包,服务端应用后回同步手持物品,保证双端一致。
 */
public class PacketUpdateOmniCore implements IMessage {

    private float damage, attackSpeed, digSpeed, armor;
    private boolean keepOnDeath, magnetEnabled;
    private Map<String, Boolean> abilities;
    private NBTTagList enchantments;

    public PacketUpdateOmniCore() {}

    public PacketUpdateOmniCore(float damage, float attackSpeed, float digSpeed, float armor, boolean keepOnDeath,
                                boolean magnetEnabled, Map<String, Boolean> abilities, NBTTagList enchantments) {
        this.damage = damage;
        this.attackSpeed = attackSpeed;
        this.digSpeed = digSpeed;
        this.armor = armor;
        this.keepOnDeath = keepOnDeath;
        this.magnetEnabled = magnetEnabled;
        this.abilities = abilities;
        this.enchantments = enchantments;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        damage = buf.readFloat();
        attackSpeed = buf.readFloat();
        digSpeed = buf.readFloat();
        armor = buf.readFloat();
        keepOnDeath = buf.readBoolean();
        magnetEnabled = buf.readBoolean();
        int n = buf.readByte();
        abilities = new LinkedHashMap<>();
        if (n >= 0 && n <= OmniCoreHelper.ALL_ABILITIES.length) {
            for (int i = 0; i < n; i++)
                abilities.put(ByteBufUtils.readUTF8String(buf), buf.readBoolean());
        } else {
            abilities = null;   // 恶意长度,放弃能力字段
        }
        NBTTagCompound tag = ByteBufUtils.readTag(buf);
        enchantments = tag != null ? tag.getTagList("list", Constants.NBT.TAG_COMPOUND) : new NBTTagList();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(damage);
        buf.writeFloat(attackSpeed);
        buf.writeFloat(digSpeed);
        buf.writeFloat(armor);
        buf.writeBoolean(keepOnDeath);
        buf.writeBoolean(magnetEnabled);
        buf.writeByte(abilities.size());
        for (Map.Entry<String, Boolean> e : abilities.entrySet()) {
            ByteBufUtils.writeUTF8String(buf, e.getKey());
            buf.writeBoolean(e.getValue());
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("list", enchantments);
        ByteBufUtils.writeTag(buf, tag);
    }

    public static class Handler implements IMessageHandler<PacketUpdateOmniCore, IMessage> {
        @Override
        public IMessage onMessage(PacketUpdateOmniCore msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServer().addScheduledTask(() -> {
                ItemStack held = player.getHeldItemMainhand();
                if (held.isEmpty() || !(held.getItem() instanceof ItemOmniCore)) return;

                if (msg.abilities != null) {
                    OmniCoreHelper.setAllAbilities(held, msg.abilities);
                }
                OmniCoreHelper.setDamage(held, msg.damage);
                OmniCoreHelper.setAttackSpeed(held, msg.attackSpeed);
                OmniCoreHelper.setDigSpeed(held, msg.digSpeed);
                OmniCoreHelper.setArmor(held, msg.armor);
                OmniCoreHelper.setKeepOnDeath(held, msg.keepOnDeath);
                OmniCoreHelper.setMagnetEnabled(held, msg.magnetEnabled);
                OmniCoreHelper.setEnchantmentList(held, msg.enchantments);

                // 服务端修改 NBT 后回同步客户端手持槽位(windowId -2 = 玩家背包)
                player.connection.sendPacket(new SPacketSetSlot(-2, player.inventory.currentItem, held));
            });
            return null;
        }
    }
}
