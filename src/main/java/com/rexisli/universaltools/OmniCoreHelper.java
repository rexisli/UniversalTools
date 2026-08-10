package com.rexisli.universaltools;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.util.Constants;

import java.util.LinkedHashMap;
import java.util.Map;

public class OmniCoreHelper {

    private static final String TAG_CORE = "OmniCore";
    private static final String TAG_DAMAGE = "OmniDamage";
    private static final String TAG_ATTACK_SPEED = "OmniAttackSpeed";
    private static final String TAG_DIG_SPEED = "OmniDigSpeed";
    private static final String TAG_KEEP = "OmniKeep";
    private static final String TAG_MAGNET = "OmniMagnet";
    private static final String TAG_ARMOR = "OmniArmor";
    private static final String TAG_ABILITIES = "OmniAbilities";
    private static final String TAG_ENCHANTS = "OmniEnchantments";
    private static final String TAG_ENCH_ID = "id";
    private static final String TAG_ENCH_LVL = "lvl";

    /** 可用能力:斧、锹、锄、剪刀(对应原版工具标签,默认全部关闭) */
    public static final String[] ALL_ABILITIES = {"axe", "shovel", "hoe", "shears"};
    /** 挖掘类能力(决定能否破坏基岩等不可破坏方块) */
    private static final String[] MINING_ABILITIES = {"axe", "shovel"};

    /** 读取用:不创建 NBT,避免高频读路径产生垃圾对象 */
    private static NBTTagCompound getCoreRead(ItemStack stack) {
        if (!stack.hasTagCompound()) return null;
        return stack.getTagCompound().getCompoundTag(TAG_CORE);
    }

    /** 写入用:必要时创建 NBT */
    private static NBTTagCompound getCoreWrite(ItemStack stack) {
        return stack.getOrCreateSubCompound(TAG_CORE);
    }

    /** 数值不设上限(适配属性修复等突破原版上限的模组),仅做下限保护与非法值防护 */
    public static float getDamage(ItemStack stack) {
        NBTTagCompound tag = getCoreRead(stack);
        float v = tag != null && tag.hasKey(TAG_DAMAGE) ? tag.getFloat(TAG_DAMAGE) : 1.0f;
        return Float.isFinite(v) ? Math.max(1, v) : 1.0f;
    }
    public static void setDamage(ItemStack stack, float v) {
        getCoreWrite(stack).setFloat(TAG_DAMAGE, Float.isFinite(v) ? Math.max(1, v) : 1.0f);
    }

    public static float getAttackSpeed(ItemStack stack) {
        NBTTagCompound tag = getCoreRead(stack);
        float v = tag != null && tag.hasKey(TAG_ATTACK_SPEED) ? tag.getFloat(TAG_ATTACK_SPEED) : 1.2f;
        return Float.isFinite(v) ? Math.max(0, v) : 1.2f;
    }
    public static void setAttackSpeed(ItemStack stack, float v) {
        getCoreWrite(stack).setFloat(TAG_ATTACK_SPEED, Float.isFinite(v) ? Math.max(0, v) : 1.2f);
    }

    public static float getDigSpeed(ItemStack stack) {
        NBTTagCompound tag = getCoreRead(stack);
        float v = tag != null && tag.hasKey(TAG_DIG_SPEED) ? tag.getFloat(TAG_DIG_SPEED) : 0f;
        return Float.isFinite(v) ? Math.max(0, v) : 0f;
    }
    public static void setDigSpeed(ItemStack stack, float v) {
        getCoreWrite(stack).setFloat(TAG_DIG_SPEED, Float.isFinite(v) ? Math.max(0, v) : 0f);
    }

    public static boolean isKeepOnDeath(ItemStack stack) {
        NBTTagCompound tag = getCoreRead(stack);
        return tag != null && tag.getBoolean(TAG_KEEP);
    }
    public static void setKeepOnDeath(ItemStack stack, boolean v) {
        getCoreWrite(stack).setBoolean(TAG_KEEP, v);
    }

    /** 存入(磁引):开启后附近的掉落物自动进入物品栏 */
    public static boolean isMagnetEnabled(ItemStack stack) {
        NBTTagCompound tag = getCoreRead(stack);
        return tag != null && tag.getBoolean(TAG_MAGNET);
    }
    public static void setMagnetEnabled(ItemStack stack, boolean v) {
        getCoreWrite(stack).setBoolean(TAG_MAGNET, v);
    }

    public static float getArmor(ItemStack stack) {
        NBTTagCompound tag = getCoreRead(stack);
        float v = tag != null && tag.hasKey(TAG_ARMOR) ? tag.getFloat(TAG_ARMOR) : 0f;
        return Float.isFinite(v) ? Math.max(0, v) : 0f;
    }
    public static void setArmor(ItemStack stack, float v) {
        getCoreWrite(stack).setFloat(TAG_ARMOR, Float.isFinite(v) ? Math.max(0, v) : 0f);
    }

    /** 工具能力默认全部关闭,开启后才给神核附加对应原版工具标签 */
    public static boolean isAbilityEnabled(ItemStack stack, String ability) {
        NBTTagCompound tag = getCoreRead(stack);
        if (tag != null && tag.hasKey(TAG_ABILITIES)) {
            NBTTagCompound ab = tag.getCompoundTag(TAG_ABILITIES);
            if (ab.hasKey(ability)) return ab.getBoolean(ability);
        }
        return false;
    }
    public static void setAbility(ItemStack stack, String ability, boolean enabled) {
        NBTTagCompound tag = getCoreWrite(stack);
        NBTTagCompound ab = tag.getCompoundTag(TAG_ABILITIES);
        ab.setBoolean(ability, enabled);
        tag.setTag(TAG_ABILITIES, ab);
    }

    public static Map<String, Boolean> getAllAbilities(ItemStack stack) {
        Map<String, Boolean> map = new LinkedHashMap<>();
        for (String a : ALL_ABILITIES) map.put(a, isAbilityEnabled(stack, a));
        return map;
    }
    public static void setAllAbilities(ItemStack stack, Map<String, Boolean> abilities) {
        NBTTagCompound tag = getCoreWrite(stack), ab = new NBTTagCompound();
        for (Map.Entry<String, Boolean> e : abilities.entrySet()) ab.setBoolean(e.getKey(), e.getValue());
        tag.setTag(TAG_ABILITIES, ab);
    }

    /** 是否具备镐/斧/锹任一挖掘能力(物品类与客户端挖掘模拟共用) */
    public static boolean hasMiningAbility(ItemStack stack) {
        for (String a : MINING_ABILITIES) {
            if (isAbilityEnabled(stack, a)) return true;
        }
        return false;
    }

    public static NBTTagList getEnchantmentList(ItemStack stack) {
        NBTTagCompound tag = getCoreRead(stack);
        return tag != null && tag.hasKey(TAG_ENCHANTS)
                ? tag.getTagList(TAG_ENCHANTS, Constants.NBT.TAG_COMPOUND)
                : new NBTTagList();
    }
    public static void setEnchantmentList(ItemStack stack, NBTTagList list) {
        getCoreWrite(stack).setTag(TAG_ENCHANTS, list);
        syncEnchToVanilla(stack, list);
    }

    /** 将自定义附魔列表同步到原版 "ench" 标签,使原版系统识别(glint、工具提示、伤害加成) */
    public static void syncEnchToVanilla(ItemStack stack, NBTTagList customList) {
        NBTTagList vanilla = new NBTTagList();
        for (int i = 0; i < customList.tagCount(); i++) {
            NBTTagCompound entry = customList.getCompoundTagAt(i);
            String id = entry.getString(TAG_ENCH_ID);
            short lvl = entry.getShort(TAG_ENCH_LVL);
            if (lvl <= 0) continue;
            Enchantment ench = Enchantment.REGISTRY.getObject(new ResourceLocation(id));
            if (ench != null) {
                NBTTagCompound t = new NBTTagCompound();
                t.setShort("id", (short) Enchantment.getEnchantmentID(ench));
                t.setShort("lvl", lvl);
                vanilla.appendTag(t);
            }
        }
        if (vanilla.tagCount() > 0) {
            stack.setTagInfo("ench", vanilla);
        } else {
            NBTTagCompound root = stack.getTagCompound();
            if (root != null) root.removeTag("ench");
        }
    }
}
