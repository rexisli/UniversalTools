package com.rexisli.universaltools.gui.buttons;

import com.rexisli.universaltools.DimensionState;
import com.rexisli.universaltools.network.PacketHandler;
import com.rexisli.universaltools.network.PacketUpdateDimension;
import net.minecraft.client.resources.I18n;

public class ButtonToggleTimeLock extends GuiActionButton {

    public ButtonToggleTimeLock(int id, int x, int y, int widthIn, int heightIn) {
        super(id, x, y, widthIn, heightIn, getLabel());
    }

    private static String getLabel() {
        return I18n.format(DimensionState.isTimeLocked()
                ? "gui.universaltools.unlock_time" : "gui.universaltools.lock_time");
    }

    @Override
    public void onClick() {
        DimensionState.setTimeLocked(!DimensionState.isTimeLocked());
        PacketHandler.sendToServer(new PacketUpdateDimension(
                DimensionState.isTimeLocked() ? PacketUpdateDimension.Action.LOCK_TIME
                        : PacketUpdateDimension.Action.UNLOCK_TIME));
        this.displayString = getLabel();
    }
}
