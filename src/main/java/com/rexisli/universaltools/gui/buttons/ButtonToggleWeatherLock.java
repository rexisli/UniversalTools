package com.rexisli.universaltools.gui.buttons;

import com.rexisli.universaltools.DimensionState;
import com.rexisli.universaltools.network.PacketHandler;
import com.rexisli.universaltools.network.PacketUpdateDimension;
import net.minecraft.client.resources.I18n;

public class ButtonToggleWeatherLock extends GuiActionButton {

    public ButtonToggleWeatherLock(int id, int x, int y, int widthIn, int heightIn) {
        super(id, x, y, widthIn, heightIn, getLabel());
    }

    private static String getLabel() {
        return I18n.format(DimensionState.isWeatherLocked()
                ? "gui.universaltools.unlock_weather" : "gui.universaltools.lock_weather");
    }

    @Override
    public void onClick() {
        DimensionState.setWeatherLocked(!DimensionState.isWeatherLocked());
        PacketHandler.sendToServer(new PacketUpdateDimension(
                DimensionState.isWeatherLocked() ? PacketUpdateDimension.Action.LOCK_WEATHER
                        : PacketUpdateDimension.Action.UNLOCK_WEATHER));
        this.displayString = getLabel();
    }
}
