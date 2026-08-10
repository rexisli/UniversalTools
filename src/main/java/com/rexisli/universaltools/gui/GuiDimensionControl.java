package com.rexisli.universaltools.gui;

import com.rexisli.universaltools.ModDimensions;
import com.rexisli.universaltools.gui.buttons.ButtonTeleport;
import com.rexisli.universaltools.gui.buttons.ButtonToggleTimeLock;
import com.rexisli.universaltools.gui.buttons.ButtonToggleWeatherLock;
import com.rexisli.universaltools.network.PacketHandler;
import com.rexisli.universaltools.network.PacketUpdateDimension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

/**
 * 维度控制面板:
 * 时间调整与天气切换请使用原版指令(/time set、/weather,仅作弊模式可用);
 * 本面板仅提供锁定时间、锁定天气与传送功能。
 */
public class GuiDimensionControl extends GuiScreen {

    private static final int GUI_WIDTH = 220;
    private static final int GUI_HEIGHT = 96;

    private ButtonToggleTimeLock btnToggleTimeLock;
    private ButtonToggleWeatherLock btnToggleWeatherLock;
    private ButtonTeleport btnTeleport;

    private int guiLeft;
    private int guiTop;

    @Override
    public void initGui() {
        super.initGui();
        this.guiLeft = (this.width - GUI_WIDTH) / 2;
        this.guiTop = (this.height - GUI_HEIGHT) / 2;

        int cx = guiLeft + 10;
        int row = guiTop + 12;

        drawCenteredString(fontRenderer, I18n.format("gui.universaltools.title"),
                guiLeft + GUI_WIDTH / 2, row, 0xFFFFFF);
        row += 38;

        // 锁定行
        btnToggleTimeLock = new ButtonToggleTimeLock(9, cx, row, 95, 18);
        btnToggleWeatherLock = new ButtonToggleWeatherLock(10, cx + 105, row, 95, 18);
        buttonList.add(btnToggleTimeLock);
        buttonList.add(btnToggleWeatherLock);
        row += 24;

        // 传送行
        btnTeleport = new ButtonTeleport(11, cx, row, GUI_WIDTH - 20, 22);
        boolean inFlatDim = Minecraft.getMinecraft().player != null
                && Minecraft.getMinecraft().player.dimension == ModDimensions.dimensionId;
        btnTeleport.displayString = I18n.format(inFlatDim
                ? "gui.universaltools.return" : "gui.universaltools.teleport");
        buttonList.add(btnTeleport);

        // 打开面板时向服务端请求当前锁定状态,保证按钮文案与真实状态一致
        PacketHandler.sendToServer(new PacketUpdateDimension(PacketUpdateDimension.Action.REQUEST));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawRect(guiLeft, guiTop, guiLeft + GUI_WIDTH, guiTop + GUI_HEIGHT, 0xFF333333);
        drawRect(guiLeft + 1, guiTop + 1, guiLeft + GUI_WIDTH - 1, guiTop + GUI_HEIGHT - 1, 0xFF555555);

        // 当前实时时间(每帧刷新,来自客户端缓存的服务器时间)
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world != null) {
            fontRenderer.drawString(I18n.format("gui.universaltools.current_time")
                            + ": " + formatWorldTime(mc.world.getWorldTime()),
                    guiLeft + 10, guiTop + 30, 0xFFFFFF);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /** 游戏刻 -> 游戏内时钟格式(0 tick = 6:00) */
    private static String formatWorldTime(long time) {
        time = Math.floorMod(time, 24000L);
        int hours = (int) ((time / 1000 + 6) % 24);
        int minutes = (int) ((time % 1000) * 60 / 1000);
        return String.format("%02d:%02d", hours, minutes);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
