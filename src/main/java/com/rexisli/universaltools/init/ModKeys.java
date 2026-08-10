package com.rexisli.universaltools.init;

import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public class ModKeys {

    public static final String CATEGORY = "key.categories.universaltools";

    /** 统一面板键:主手持神核时打开神核面板,否则打开维度面板 */
    public static KeyBinding openPanelKey = new KeyBinding(
            "key.universaltools.open_panel", Keyboard.KEY_EQUALS, CATEGORY);
}
