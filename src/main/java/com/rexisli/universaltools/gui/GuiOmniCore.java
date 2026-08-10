package com.rexisli.universaltools.gui;

import com.rexisli.universaltools.OmniCoreHelper;
import com.rexisli.universaltools.network.PacketHandler;
import com.rexisli.universaltools.network.PacketUpdateOmniCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.client.config.GuiButtonExt;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class GuiOmniCore extends GuiScreen {

    private static final int W = 250, H = 250;

    private final EntityPlayer player;
    private GuiTextField dmgField, spdField, digField, armorField;
    private GuiButton keepBtn, magnetBtn, saveBtn, enchantBtn;

    public GuiOmniCore(EntityPlayer player) {
        this.player = player;
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();

        int cx = (width - W) / 2, cy = (height - H) / 2;
        ItemStack held = player.getHeldItemMainhand();

        int shift = 18;

        dmgField = new GuiTextField(100, fontRenderer, cx + 115, cy + 8 + shift, 60, 16);
        dmgField.setMaxStringLength(12);
        dmgField.setText(String.valueOf((int) OmniCoreHelper.getDamage(held)));

        spdField = new GuiTextField(101, fontRenderer, cx + 115, cy + 26 + shift, 60, 16);
        spdField.setMaxStringLength(6);
        spdField.setText(String.valueOf(OmniCoreHelper.getAttackSpeed(held)));

        digField = new GuiTextField(102, fontRenderer, cx + 115, cy + 44 + shift, 60, 16);
        digField.setMaxStringLength(6);
        digField.setText(String.valueOf(OmniCoreHelper.getDigSpeed(held)));

        armorField = new GuiTextField(103, fontRenderer, cx + 115, cy + 62 + shift, 60, 16);
        armorField.setMaxStringLength(6);
        armorField.setText(String.valueOf((int) OmniCoreHelper.getArmor(held)));

        keepBtn = addButton(new GuiButtonExt(9000, cx + 10, cy + 84 + shift, 100, 18,
                I18n.format(OmniCoreHelper.isKeepOnDeath(held) ? "omncore.gui.keep_on" : "omncore.gui.keep_off")));
        magnetBtn = addButton(new GuiButtonExt(9001, cx + 115, cy + 84 + shift, 100, 18,
                I18n.format(OmniCoreHelper.isMagnetEnabled(held) ? "omncore.gui.magnet_on" : "omncore.gui.magnet_off")));

        int row = cy + 108 + shift;
        int abId = 2000;
        String[][] rows = {{"axe","shovel"},{"hoe","shears"}};
        for (String[] pair : rows) {
            for (int i = 0; i < 2; i++) {
                if (pair[i].isEmpty()) continue;
                boolean en = OmniCoreHelper.isAbilityEnabled(held, pair[i]);
                String label = I18n.format("omncore.ability." + pair[i]) + ": "
                        + I18n.format(en ? "omncore.gui.on" : "omncore.gui.off");
                addButton(new GuiButtonExt(abId++, cx + 10 + i * 110, row, 105, 16, label));
            }
            row += 18;
        }

        enchantBtn = addButton(new GuiButtonExt(9998, cx + 10, row + 4, 105, 18,
                I18n.format("omncore.gui.enchant_config")));
        saveBtn = addButton(new GuiButtonExt(9999, cx + 125, row + 4, 105, 18,
                I18n.format("omncore.gui.save")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == saveBtn) saveAndClose();
        else if (button == enchantBtn)
            Minecraft.getMinecraft().displayGuiScreen(new GuiEnchantConfig(player));
        else if (button == keepBtn) {
            ItemStack held = player.getHeldItemMainhand();
            boolean now = !OmniCoreHelper.isKeepOnDeath(held);
            OmniCoreHelper.setKeepOnDeath(held, now);
            keepBtn.displayString = I18n.format(now ? "omncore.gui.keep_on" : "omncore.gui.keep_off");
            sendSync(held);   // 立即同步到服务端,死亡不掉落才真正生效
        } else if (button == magnetBtn) {
            ItemStack held = player.getHeldItemMainhand();
            boolean now = !OmniCoreHelper.isMagnetEnabled(held);
            OmniCoreHelper.setMagnetEnabled(held, now);
            magnetBtn.displayString = I18n.format(now ? "omncore.gui.magnet_on" : "omncore.gui.magnet_off");
            sendSync(held);   // 立即同步到服务端,磁引才真正生效
        } else if (button.id >= 2000 && button.id < 2000 + OmniCoreHelper.ALL_ABILITIES.length) {
            String a = OmniCoreHelper.ALL_ABILITIES[button.id - 2000];
            ItemStack held = player.getHeldItemMainhand();
            boolean now = !OmniCoreHelper.isAbilityEnabled(held, a);
            OmniCoreHelper.setAbility(held, a, now);
            button.displayString = I18n.format("omncore.ability." + a) + ": "
                    + I18n.format(now ? "omncore.gui.on" : "omncore.gui.off");
            sendSync(held);   // 与 keep 开关一致,修改即时同步到服务端
        }
    }

    @Override
    protected void keyTyped(char c, int code) throws IOException {
        if (dmgField.textboxKeyTyped(c, code) || spdField.textboxKeyTyped(c, code)
                || digField.textboxKeyTyped(c, code) || armorField.textboxKeyTyped(c, code))
            return;
        super.keyTyped(c, code);
    }

    @Override
    protected void mouseClicked(int x, int y, int btn) throws IOException {
        dmgField.mouseClicked(x, y, btn);
        spdField.mouseClicked(x, y, btn);
        digField.mouseClicked(x, y, btn);
        armorField.mouseClicked(x, y, btn);
        super.mouseClicked(x, y, btn);
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        int cx = (width - W) / 2, cy = (height - H) / 2;
        drawRect(cx, cy, cx + W, cy + H, 0xFF333333);
        drawRect(cx + 1, cy + 1, cx + W - 1, cy + H - 1, 0xFF555555);
        int shift = 18;
        drawCenteredString(fontRenderer, I18n.format("omncore.gui.title"), width / 2, cy + 4, 0xFFFFFF);
        fontRenderer.drawString(I18n.format("omncore.gui.damage"), cx + 10, cy + 10 + shift, 0xCCCCCC);
        fontRenderer.drawString(I18n.format("omncore.gui.attack_speed"), cx + 10, cy + 28 + shift, 0xCCCCCC);
        fontRenderer.drawString(I18n.format("omncore.gui.dig_speed"), cx + 10, cy + 46 + shift, 0xCCCCCC);
        fontRenderer.drawString(I18n.format("omncore.gui.armor"), cx + 10, cy + 64 + shift, 0xCCCCCC);
        fontRenderer.drawString(I18n.format("omncore.gui.abilities"), cx + 10, cy + 108 + shift, 0xFFFFFF);
        super.drawScreen(mx, my, pt);
        dmgField.drawTextBox(); spdField.drawTextBox();
        digField.drawTextBox(); armorField.drawTextBox();
    }

    @Override public boolean doesGuiPauseGame() { return false; }
    @Override public void onGuiClosed() { Keyboard.enableRepeatEvents(false); super.onGuiClosed(); }

    private void saveAndClose() {
        ItemStack held = player.getHeldItemMainhand();
        float dmg = 1, spd = 1.2f, dig = 0, armor = 0;
        // 数值不设原版上限(适配属性修复等模组),仅做下限保护
        try { dmg = Math.max(1, Float.parseFloat(dmgField.getText())); } catch (Exception ignored) {}
        try { spd = Math.max(0, Float.parseFloat(spdField.getText())); } catch (Exception ignored) {}
        try { dig = Math.max(0, Float.parseFloat(digField.getText())); } catch (Exception ignored) {}
        try { armor = Math.max(0, Float.parseFloat(armorField.getText())); } catch (Exception ignored) {}

        Map<String, Boolean> ab = new LinkedHashMap<>();
        for (String a : OmniCoreHelper.ALL_ABILITIES)
            ab.put(a, OmniCoreHelper.isAbilityEnabled(held, a));

        OmniCoreHelper.setDamage(held, dmg);
        OmniCoreHelper.setAttackSpeed(held, spd);
        OmniCoreHelper.setDigSpeed(held, dig);
        OmniCoreHelper.setArmor(held, armor);
        OmniCoreHelper.setAllAbilities(held, ab);

        PacketHandler.sendToServer(new PacketUpdateOmniCore(dmg, spd, dig, armor,
                OmniCoreHelper.isKeepOnDeath(held), OmniCoreHelper.isMagnetEnabled(held),
                ab, OmniCoreHelper.getEnchantmentList(held)));
        Minecraft.getMinecraft().displayGuiScreen(null);
    }

    /** 将当前手持神核的全部配置发送到服务端(keep/存入等即时修改共用) */
    private void sendSync(ItemStack held) {
        PacketHandler.sendToServer(new PacketUpdateOmniCore(
                OmniCoreHelper.getDamage(held),
                OmniCoreHelper.getAttackSpeed(held),
                OmniCoreHelper.getDigSpeed(held),
                OmniCoreHelper.getArmor(held),
                OmniCoreHelper.isKeepOnDeath(held),
                OmniCoreHelper.isMagnetEnabled(held),
                OmniCoreHelper.getAllAbilities(held),
                OmniCoreHelper.getEnchantmentList(held)));
    }
}
