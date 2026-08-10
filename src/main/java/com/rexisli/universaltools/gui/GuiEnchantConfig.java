package com.rexisli.universaltools.gui;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.network.PacketHandler;
import com.rexisli.universaltools.network.PacketUpdateOmniCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.fml.client.config.GuiButtonExt;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 附魔配置面板:
 * - 所有编辑先暂存于 pendingLevels,不触碰神核 NBT,确认(保存)时才一次性全部应用
 * - 滚动/翻页不丢失已输入的参数(全量暂存)
 * - 关闭面板(返回/ESC)保留暂存参数,下次打开自动恢复
 */
public class GuiEnchantConfig extends GuiScreen {

    private static final int W = 310, H = 250;
    private static final int VISIBLE_ROWS = 12;
    private static final int MAX_LEVEL = 255;

    private final EntityPlayer player;
    private final List<Enchantment> allEnchants = new ArrayList<>();
    private final Map<String, GuiTextField> levelFields = new LinkedHashMap<>();
    private final Map<String, Integer> pendingLevels = new LinkedHashMap<>();
    private GuiButton saveBtn, backBtn;
    private int scroll;
    private boolean confirmed;

    /** 上次未确认的附魔参数(会话内跨打开保留,不写入神核) */
    private static Map<String, Integer> lastPending;

    public GuiEnchantConfig(EntityPlayer player) {
        this.player = player;
        // 附魔列表取自 Forge 注册表(Enchantment.REGISTRY),包含原版与所有模组注册的附魔,
        // 而非硬编码原版列表;保存/同步同样按注册表解析 id,模组附魔可正常生效。
        for (Enchantment e : Enchantment.REGISTRY) allEnchants.add(e);

        if (lastPending != null) {
            // 恢复上次打开的未确认参数
            pendingLevels.putAll(lastPending);
        } else {
            // 首次打开:从神核当前附魔读取
            ItemStack held = player.getHeldItemMainhand();
            NBTTagList list = OmniCoreHelper.getEnchantmentList(held);
            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound t = list.getCompoundTagAt(i);
                pendingLevels.put(t.getString("id"), (int) t.getShort("lvl"));
            }
        }
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        levelFields.clear();

        int cx = (width - W) / 2, cy = (height - H) / 2;

        backBtn = addButton(new GuiButtonExt(0, cx + 5, cy + H - 28, 50, 18, I18n.format("omncore.gui.back")));
        saveBtn = addButton(new GuiButtonExt(1, cx + 250, cy + H - 28, 50, 18, I18n.format("omncore.gui.save")));

        rebuildFields();
    }

    /** 仅重建可见行,值一律取自全量暂存 pendingLevels(滚动不丢) */
    private void rebuildFields() {
        int cx = (width - W) / 2, cy = (height - H) / 2;
        levelFields.clear();
        int end = Math.min(allEnchants.size(), scroll + VISIBLE_ROWS);
        for (int i = scroll; i < end; i++) {
            Enchantment e = allEnchants.get(i);
            GuiTextField tf = new GuiTextField(100 + i, fontRenderer, cx + 260, cy + 36 + (i - scroll) * 15, 40, 12);
            tf.setMaxStringLength(4);
            tf.setText(String.valueOf(pendingLevels.getOrDefault(e.getRegistryName().toString(), 0)));
            levelFields.put(e.getRegistryName().toString(), tf);
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        for (Map.Entry<String, GuiTextField> e : levelFields.entrySet()) {
            if (e.getValue().textboxKeyTyped(c, code)) {
                // 编辑只更新暂存,不写神核
                try {
                    pendingLevels.put(e.getKey(),
                            Math.max(0, Math.min(MAX_LEVEL, Integer.parseInt(e.getValue().getText()))));
                } catch (Exception ignored) {
                    pendingLevels.put(e.getKey(), 0);
                }
                return;
            }
        }
        super.keyTyped(c, code);
    }

    @Override
    protected void mouseClicked(int x, int y, int btn) throws IOException {
        for (GuiTextField tf : levelFields.values()) tf.mouseClicked(x, y, btn);
        super.mouseClicked(x, y, btn);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int dw = org.lwjgl.input.Mouse.getEventDWheel();
        if (dw != 0) {
            int max = Math.max(0, allEnchants.size() - VISIBLE_ROWS);
            scroll = Math.max(0, Math.min(max, scroll - dw / 120));
            rebuildFields();
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == saveBtn) saveAndClose();
        else if (button == backBtn)
            Minecraft.getMinecraft().displayGuiScreen(new GuiOmniCore(player));
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        int cx = (width - W) / 2, cy = (height - H) / 2;
        drawRect(cx, cy, cx + W, cy + H, 0xFF333333);
        drawRect(cx + 1, cy + 1, cx + W - 1, cy + H - 1, 0xFF555555);
        drawCenteredString(fontRenderer, I18n.format("omncore.gui.enchant_title"), width / 2, cy + 8, 0xFFFFFF);
        fontRenderer.drawString(I18n.format("omncore.gui.enchant_name"), cx + 8, cy + 22, 0xFFFFFF);
        fontRenderer.drawString(I18n.format("omncore.gui.level"), cx + 260, cy + 22, 0xFFFFFF);
        drawRect(cx + 5, cy + 34, cx + W - 5, cy + H - 32, 0xFF444444);

        int end = Math.min(allEnchants.size(), scroll + VISIBLE_ROWS);
        for (int i = scroll; i < end; i++) {
            Enchantment e = allEnchants.get(i);
            drawString(fontRenderer, I18n.format(e.getName()), cx + 8, cy + 36 + (i - scroll) * 15, 0xCCCCCC);
        }

        super.drawScreen(mx, my, pt);
        for (GuiTextField tf : levelFields.values()) tf.drawTextBox();
    }

    @Override public boolean doesGuiPauseGame() { return false; }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        // 确认保存后不保留(下次从神核读取);未确认则保留暂存供下次打开恢复
        if (!confirmed) {
            lastPending = new HashMap<>(pendingLevels);
        }
        super.onGuiClosed();
    }

    /** 确认:一次性把全部暂存附魔写入神核并同步服务端 */
    private void saveAndClose() {
        confirmed = true;
        NBTTagList list = new NBTTagList();
        for (Map.Entry<String, Integer> e : pendingLevels.entrySet()) {
            if (e.getValue() <= 0) continue;
            NBTTagCompound t = new NBTTagCompound();
            t.setString("id", e.getKey());
            t.setShort("lvl", e.getValue().shortValue());
            list.appendTag(t);
        }

        ItemStack held = player.getHeldItemMainhand();
        OmniCoreHelper.setEnchantmentList(held, list);
        PacketHandler.sendToServer(new PacketUpdateOmniCore(
                OmniCoreHelper.getDamage(held),
                OmniCoreHelper.getAttackSpeed(held),
                OmniCoreHelper.getDigSpeed(held),
                OmniCoreHelper.getArmor(held),
                OmniCoreHelper.isKeepOnDeath(held),
                OmniCoreHelper.isMagnetEnabled(held),
                OmniCoreHelper.getAllAbilities(held),
                list));

        Minecraft.getMinecraft().displayGuiScreen(new GuiOmniCore(player));
    }
}
