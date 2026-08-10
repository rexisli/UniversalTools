package com.rexisli.universaltools.item;

import com.google.common.collect.Multimap;
import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.Tags;
import com.rexisli.universaltools.handler.MagnetHandler;
import com.rexisli.universaltools.init.ModCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

public class ItemOmniCore extends Item {

    /** 工具能力冲突时的优先级:剪刀 > 锄 > 锹 > 斧(同时开启多个时只生效一个) */
    private static final String[] TOOL_PRIORITY = {"shears", "hoe", "shovel", "axe"};

    /** 流动彩虹颜色表(红橙黄绿青蓝紫) */
    private static final String[] RAINBOW_COLORS = {"\u00A7c", "\u00A76", "\u00A7e", "\u00A7a", "\u00A7b", "\u00A79", "\u00A7d"};

    public ItemOmniCore() {
        setRegistryName(Tags.MOD_ID, "omncore");
        setTranslationKey(Tags.MOD_ID + ".omncore");
        setCreativeTab(ModCreativeTabs.UNIVERSALTOOLS);
        setMaxStackSize(1);
        setMaxDamage(0);
    }

    @Override public boolean isDamageable() { return false; }
    @Override public boolean isEnchantable(ItemStack stack) { return false; }
    @Override public boolean getIsRepairable(ItemStack toRepair, ItemStack repair) { return false; }

    /**
     * 物品名称显示为不断流动的彩虹色:
     * 每 50ms 颜色整体偏移一格,颜色沿名称循环流动(纯显示效果)。
     */
    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String name = super.getItemStackDisplayName(stack);
        if (name.isEmpty()) return name;
        int offset = (int) ((System.currentTimeMillis() / 50) % RAINBOW_COLORS.length);
        StringBuilder sb = new StringBuilder(name.length() * 3);
        for (int i = 0; i < name.length(); i++) {
            sb.append(RAINBOW_COLORS[(offset + i) % RAINBOW_COLORS.length]).append(name.charAt(i));
        }
        return sb.toString();
    }

    @Override
    public boolean canDestroyBlockInCreative(World world, BlockPos pos, ItemStack stack, EntityPlayer player) {
        return true;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, IBlockState state) {
        float dig = OmniCoreHelper.getDigSpeed(stack);
        if (dig == 0) return Float.MAX_VALUE;   // 秒破
        return 5.0F / dig;
    }

    @Override
    public boolean onBlockDestroyed(ItemStack stack, World worldIn, IBlockState state, BlockPos pos, EntityLivingBase entity) {
        return true;
    }

    /** 神核可收获一切方块(掉落),挖掘等级见 getHarvestLevel */
    @Override
    public boolean canHarvestBlock(IBlockState state, ItemStack stack) {
        return true;
    }

    @Override
    public boolean canHarvestBlock(IBlockState blockIn) {
        return true;
    }

    /**
     * 挖掘等级拉到最高(适配其他模组的高等级方块):
     * 神核对所有工具类都返回最高等级,同时"是"所有原版工具(锹/斧/镐/剪刀等),
     * 因此任何模组方块都能被神核正确挖掘并掉落。
     */
    @Override
    public int getHarvestLevel(ItemStack stack, String toolClass, EntityPlayer player, IBlockState blockState) {
        return Integer.MAX_VALUE;
    }

    /** 按优先级返回当前生效的工具类(剪刀 > 锄 > 锹 > 斧),未开启任何能力时返回 null */
    public String getActiveToolClass(ItemStack stack) {
        for (String t : TOOL_PRIORITY) {
            if (OmniCoreHelper.isAbilityEnabled(stack, t)) return t;
        }
        return null;
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> m = super.getAttributeModifiers(slot, stack);
        if (slot == EntityEquipmentSlot.MAINHAND) {
            m.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                    new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "OmniCore dmg", OmniCoreHelper.getDamage(stack), 0));
            float spd = OmniCoreHelper.getAttackSpeed(stack);
            m.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),
                    new AttributeModifier(ATTACK_SPEED_MODIFIER, "OmniCore spd", spd - 4.0, 0));
        }
        return m;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return stack.isItemEnchanted();
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World w, List<String> t, ITooltipFlag f) {
        t.add(TextFormatting.GRAY + net.minecraft.client.resources.I18n.format("omncore.tooltip.damage")
                + ": " + TextFormatting.WHITE + String.format("%.1f", OmniCoreHelper.getDamage(stack)));
        t.add(TextFormatting.GRAY + net.minecraft.client.resources.I18n.format("omncore.tooltip.speed")
                + ": " + TextFormatting.WHITE + String.format("%.1f", OmniCoreHelper.getAttackSpeed(stack)));
        if (OmniCoreHelper.isKeepOnDeath(stack))
            t.add(TextFormatting.GOLD + net.minecraft.client.resources.I18n.format("omncore.tooltip.keep"));
        if (OmniCoreHelper.isMagnetEnabled(stack))
            t.add(TextFormatting.GOLD + net.minecraft.client.resources.I18n.format("omncore.tooltip.magnet"));
        float armor = OmniCoreHelper.getArmor(stack);
        if (armor > 0)
            t.add(TextFormatting.GRAY + net.minecraft.client.resources.I18n.format("omncore.tooltip.armor") + ": " + TextFormatting.WHITE + String.format("+%.0f", armor));
        String tool = getActiveToolClass(stack);
        if (tool != null)
            t.add(TextFormatting.GRAY + net.minecraft.client.resources.I18n.format("omncore.tooltip.tool")
                    + ": " + TextFormatting.WHITE + net.minecraft.client.resources.I18n.format("omncore.ability." + tool));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slot) { return false; }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) { return true; }

    /** 按当前生效工具类执行原版工具行为(锹=草径、锄=耕地;斧无右键行为) */
    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        String tool = getActiveToolClass(player.getHeldItem(hand));
        if (tool == null) return EnumActionResult.PASS;
        switch (tool) {
            case "shovel":
                return onShovelUse(player, world, pos, hand, facing);
            case "hoe":
                return onHoeUse(player, world, pos, hand, facing);
            default:
                return EnumActionResult.PASS;
        }
    }

    /** 锹:草方块 -> 草径(原版 ItemSpade 行为) */
    private EnumActionResult onShovelUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing) {
        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(pos, facing, stack)) return EnumActionResult.FAIL;
        IBlockState state = world.getBlockState(pos);
        if (facing != EnumFacing.DOWN && world.getBlockState(pos.up()).getMaterial() == Material.AIR
                && state.getBlock() == Blocks.GRASS) {
            world.playSound(player, pos, SoundEvents.ITEM_SHOVEL_FLATTEN, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (!world.isRemote) {
                world.setBlockState(pos, Blocks.GRASS_PATH.getDefaultState(), 11);
            }
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.PASS;
    }

    /** 锄:草/草径/泥土 -> 耕地,粗泥 -> 泥土(原版 ItemHoe 行为) */
    private EnumActionResult onHoeUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing facing) {
        ItemStack stack = player.getHeldItem(hand);
        if (!player.canPlayerEdit(pos, facing, stack)) return EnumActionResult.FAIL;
        if (facing == EnumFacing.DOWN || !world.isAirBlock(pos.up())) return EnumActionResult.PASS;

        IBlockState state = world.getBlockState(pos);
        Block block = state.getBlock();
        IBlockState target = null;
        if (block == Blocks.GRASS || block == Blocks.GRASS_PATH) {
            target = Blocks.FARMLAND.getDefaultState();
        } else if (block == Blocks.DIRT) {
            BlockDirt.DirtType type = state.getValue(BlockDirt.VARIANT);
            if (type == BlockDirt.DirtType.DIRT) {
                target = Blocks.FARMLAND.getDefaultState();
            } else if (type == BlockDirt.DirtType.COARSE_DIRT) {
                target = Blocks.DIRT.getDefaultState().withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.DIRT);
            }
        }
        if (target == null) return EnumActionResult.PASS;

        world.playSound(player, pos, SoundEvents.ITEM_HOE_TILL, SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (!world.isRemote) {
            world.setBlockState(pos, target, 11);
        }
        return EnumActionResult.SUCCESS;
    }

    /**
     * 剪刀:剪羊毛(原版 1.12.2 EntitySheep.processInteract 的剪羊毛逻辑。
     * 原版硬编码判断手持 == Items.SHEARS,无法委托,此处内联等价行为)
     */
    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (!"shears".equals(getActiveToolClass(stack))) return false;
        if (!(target instanceof EntitySheep)) return false;

        EntitySheep sheep = (EntitySheep) target;
        if (sheep.getSheared() || sheep.isChild()) return false;

        if (!player.world.isRemote) {
            sheep.setSheared(true);
            // 先记录羊毛产生位置,生成的羊毛视为神核引起的掉落,供"存入"收集
            MagnetHandler.recordDropOrigin(player.world, new BlockPos(sheep.posX, sheep.posY, sheep.posZ), player);
            int count = 1 + sheep.getRNG().nextInt(3);
            for (int i = 0; i < count; i++) {
                EntityItem item = sheep.entityDropItem(
                        new ItemStack(Item.getItemFromBlock(Blocks.WOOL), 1, sheep.getFleeceColor().getMetadata()), 1.0F);
                if (item != null) {
                    item.motionY += sheep.getRNG().nextFloat() * 0.05F;
                }
            }
        }
        return true;
    }

    /**
     * 左键破坏时的完整获取拦截(服务端 tryHarvestBlock 钩子):
     * - 剪刀:树叶/藤蔓/蜘蛛网以方块形式完整掉落(原版剪刀行为)
     * 命中时返回 true 取消原版破坏流程。
     */
    @Override
    public boolean onBlockStartBreak(ItemStack itemstack, BlockPos pos, EntityPlayer player) {
        IBlockState state = player.world.getBlockState(pos);
        Block block = state.getBlock();

        if ("shears".equals(getActiveToolClass(itemstack))) {
            if (block instanceof BlockLeaves || block == Blocks.VINE || block == Blocks.WEB) {
                Block.spawnAsEntity(player.world, pos, new ItemStack(Item.getItemFromBlock(block), 1, block.damageDropped(state)));
                player.world.setBlockToAir(pos);
                return true;
            }
        }
        return false;
    }
}
