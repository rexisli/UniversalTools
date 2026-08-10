package com.rexisli.universaltools.gui.buttons;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;

public abstract class GuiActionButton extends GuiButton {

    public GuiActionButton(int id, int x, int y, int widthIn, int heightIn, String buttonText) {
        super(id, x, y, widthIn, heightIn, buttonText);
    }

    @Override
    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        if (super.mousePressed(mc, mouseX, mouseY)) {
            onClick();
            return true;
        }
        return false;
    }

    public abstract void onClick();
}
