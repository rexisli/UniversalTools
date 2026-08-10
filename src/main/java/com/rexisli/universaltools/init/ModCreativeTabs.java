package com.rexisli.universaltools.init;

import com.rexisli.universaltools.Tags;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;

public class ModCreativeTabs {

    /** 本模组专属创造物品栏,图标为 CPU0(omncore) */
    public static final CreativeTabs UNIVERSALTOOLS = new CreativeTabs(Tags.MOD_ID) {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(ModItems.OMNICORE);
        }
    };
}
