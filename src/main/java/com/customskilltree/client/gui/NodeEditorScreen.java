package com.customskilltree.client.gui;

import com.customskilltree.data.SkillNode;
import com.customskilltree.data.SkillPerk;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class NodeEditorScreen extends Screen {
    private final SkillTreeScreen parent;
    private final SkillNode node;

    private EditBox nameBox;
    private EditBox descBox;
    private EditBox costBox;
    private EditBox amountBox;
    private Button perkButton;
    private SkillPerk selectedPerk;

    public NodeEditorScreen(SkillTreeScreen parent, SkillNode node) {
        super(Component.literal("Edit Skill"));
        this.parent = parent;
        this.node = node;
        this.selectedPerk = node.getPerk();
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int top = Math.max(24, this.height / 2 - 96);
        int fieldW = 210;
        int left = cx - fieldW / 2;

        nameBox = new EditBox(this.font, left, top + 18, fieldW, 18, Component.literal("Name"));
        nameBox.setMaxLength(40);
        nameBox.setValue(node.name);
        addRenderableWidget(nameBox);

        descBox = new EditBox(this.font, left, top + 52, fieldW, 18, Component.literal("Description"));
        descBox.setMaxLength(120);
        descBox.setValue(node.description);
        addRenderableWidget(descBox);

        costBox = new EditBox(this.font, left, top + 86, 98, 18, Component.literal("Cost"));
        costBox.setMaxLength(5);
        costBox.setValue(String.valueOf(node.cost));
        addRenderableWidget(costBox);

        amountBox = new EditBox(this.font, left + 112, top + 86, 98, 18, Component.literal("Amount"));
        amountBox.setMaxLength(10);
        amountBox.setValue(String.valueOf(node.amount));
        addRenderableWidget(amountBox);

        perkButton = Button.builder(
                        Component.literal("Perk: " + selectedPerk.getDisplayName()),
                        btn -> {
                            selectedPerk = selectedPerk.next();
                            btn.setMessage(Component.literal("Perk: " + selectedPerk.getDisplayName()));
                        })
                .bounds(left, top + 116, fieldW, 20)
                .build();
        addRenderableWidget(perkButton);

        addRenderableWidget(Button.builder(Component.literal("Done"), btn -> applyAndClose())
                .bounds(left, top + 148, 100, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("Cancel"), btn -> onClose())
                .bounds(left + 110, top + 148, 100, 20)
                .build());
    }

    private void applyAndClose() {
        String newName = nameBox.getValue().trim();
        if (!newName.isEmpty()) node.name = newName;
        node.description = descBox.getValue().trim();
        node.perk = selectedPerk.name();

        try {
            node.cost = Math.max(1, Integer.parseInt(costBox.getValue().trim()));
        } catch (NumberFormatException ignored) {}

        try {
            double val = Double.parseDouble(amountBox.getValue().trim());
            if (Double.isFinite(val)) node.amount = val;
        } catch (NumberFormatException ignored) {}

        parent.markDirty();
        onClose();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(parent);
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);

        int cx = this.width / 2;
        int top = Math.max(24, this.height / 2 - 96);
        int left = cx - 105;

        g.fill(left - 14, top - 14, left + 224, top + 182, 0xEE181D24);
        drawOutline(g, left - 14, top - 14, 238, 196, 0xFF58D68D);

        g.drawCenteredString(this.font, "Edit Skill Node", cx, top - 4, 0xFFFFFFFF);
        g.drawString(this.font, "Name", left, top + 8, 0xFFCCCCCC, false);
        g.drawString(this.font, "Description", left, top + 42, 0xFFCCCCCC, false);
        g.drawString(this.font, "Cost (pts)", left, top + 76, 0xFFCCCCCC, false);
        g.drawString(this.font, "Amount (0.10 = 10%)", left + 112, top + 76, 0xFFCCCCCC, false);

        super.render(g, mouseX, mouseY, partialTick);
    }

    private static void drawOutline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }
}
