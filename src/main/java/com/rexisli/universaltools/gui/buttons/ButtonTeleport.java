package com.rexisli.universaltools.gui.buttons;

import com.rexisli.universaltools.network.PacketHandler;
import com.rexisli.universaltools.network.PacketUpdateDimension;
import net.minecraft.client.Minecraft;

public class ButtonTeleport extends GuiActionButton {

    public ButtonTeleport(int id, int x, int y, int widthIn, int heightIn) {
        super(id, x, y, widthIn, heightIn, "");
    }

    @Override
    public void onClick() {
        Minecraft.getMinecraft().displayGuiScreen(null);
        PacketHandler.sendToServer(new PacketUpdateDimension(PacketUpdateDimension.Action.TELEPORT));
    }
}
