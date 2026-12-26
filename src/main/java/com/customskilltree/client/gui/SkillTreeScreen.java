package com.customskilltree.client.gui;

import com.customskilltree.client.ClientKeybinds;
import com.customskilltree.client.ClientSkillState;
import com.customskilltree.data.SkillNode;
import com.customskilltree.data.SkillTreeData;
import com.customskilltree.network.C2SResetSkillsPacket;
import com.customskilltree.network.C2SSaveTreePacket;
import com.customskilltree.network.C2SUnlockNodePacket;
import com.customskilltree.network.ModNetwork;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class SkillTreeScreen extends Screen {
    private static final int NODE_W = 94;
    private static final int NODE_H = 34;
    private static final int HEADER_H = 30;
    private static final int FOOTER_H_EDIT = 44;
    private static final int FOOTER_H_VIEW = 22;

    private SkillTreeData workingTree;
    private boolean editMode = false;
    private boolean linkMode = false;
    private boolean dirty = false;

    private String selectedId = null;
    private String draggingId = null;
    private double dragOffsetX = 0;
    private double dragOffsetY = 0;
    private boolean panning = false;
    private double panX = 0;
    private double panY = 0;
    private double lastMouseX = 0;
    private double lastMouseY = 0;
    private long lastClickTime = 0L;
    private String lastClickId = null;

    private Button editToggleBtn;
    private Button addBtn;
    private Button editNodeBtn;
    private Button linkBtn;
    private Button deleteBtn;
    private Button saveBtn;

    public SkillTreeScreen() {
        super(Component.literal("Skill Tree"));
        this.workingTree = ClientSkillState.getTree().copy();
    }

    public void onServerTreeSynced() {
        if (!editMode || !dirty) {
            this.workingTree = ClientSkillState.getTree().copy();
            this.dirty = false;
        }
        rebuildButtons();
    }

    public void markDirty() {
        this.dirty = true;
        updateButtonLabels();
    }

    private int currentFooterH() {
        return editMode ? FOOTER_H_EDIT : FOOTER_H_VIEW;
    }

    @Override
    protected void init() {
        rebuildButtons();
    }

    private void rebuildButtons() {
        this.clearWidgets();

        int right = this.width - 8;
        addRenderableWidget(Button.builder(Component.literal("Reset"),
                        btn -> ModNetwork.sendToServer(new C2SResetSkillsPacket()))
                .bounds(right - 48, 5, 48, 20)
                .build());
        right -= 54;

        boolean canShowEdit = ClientSkillState.canEdit()
                || (this.minecraft != null && this.minecraft.player != null && this.minecraft.player.isCreative());

        if (canShowEdit) {
            editToggleBtn = addRenderableWidget(Button.builder(
                            Component.literal(editMode ? "Edit: ON" : "Edit: OFF"),
                            btn -> {
                                editMode = !editMode;
                                linkMode = false;
                                draggingId = null;
                                if (!editMode) {
                                    workingTree = ClientSkillState.getTree().copy();
                                    dirty = false;
                                    selectedId = null;
                                }
                                rebuildButtons();
                            })
                    .bounds(right - 68, 5, 68, 20)
                    .build());
        } else {
            editToggleBtn = null;
        }

        if (editMode) {
            int fy = this.height - 24;
            int bx = Math.max(4, this.width / 2 - 151);

            addBtn = addRenderableWidget(Button.builder(Component.literal("+ Add"), btn -> addNewNode())
                    .bounds(bx, fy, 54, 20).build());
            bx += 58;

            editNodeBtn = addRenderableWidget(Button.builder(Component.literal("Edit"), btn -> openNodeEditor())
                    .bounds(bx, fy, 52, 20).build());
            bx += 56;

            linkBtn = addRenderableWidget(Button.builder(
                            Component.literal(linkMode ? "Link: ON" : "Link"),
                            btn -> {
                                linkMode = !linkMode;
                                updateButtonLabels();
                            })
                    .bounds(bx, fy, 64, 20).build());
            bx += 68;

            deleteBtn = addRenderableWidget(Button.builder(Component.literal("Delete"), btn -> deleteSelected())
                    .bounds(bx, fy, 58, 20).build());
            bx += 62;

            saveBtn = addRenderableWidget(Button.builder(
                            Component.literal(dirty ? "Save*" : "Save"),
                            btn -> saveToServer())
                    .bounds(bx, fy, 58, 20).build());
            updateButtonLabels();
        } else {
            addBtn = null;
            editNodeBtn = null;
            linkBtn = null;
            deleteBtn = null;
            saveBtn = null;
        }
    }

    private void updateButtonLabels() {
        boolean hasSel = selectedId != null && activeTree().findNode(selectedId) != null;
        if (editNodeBtn != null) editNodeBtn.active = hasSel;
        if (linkBtn != null) {
            linkBtn.active = hasSel;
            linkBtn.setMessage(Component.literal(linkMode ? "Link: ON" : "Link"));
        }
        if (deleteBtn != null) deleteBtn.active = hasSel;
        if (saveBtn != null) {
            saveBtn.setMessage(Component.literal(dirty ? "Save*" : "Save"));
        }
    }

    private SkillTreeData activeTree() {
        return editMode ? workingTree : ClientSkillState.getTree();
    }

    private int centerX() {
        return this.width / 2 + (int) Math.round(panX);
    }

    private int centerY() {
        int canvasBottom = this.height - currentFooterH();
        return (HEADER_H + canvasBottom) / 2 + (int) Math.round(panY);
    }

    private int nodeScreenX(SkillNode node) {
        return centerX() + node.x - NODE_W / 2;
    }

    private int nodeScreenY(SkillNode node) {
        return centerY() + node.y - NODE_H / 2;
    }

    private SkillNode findNodeAt(double mx, double my) {
        List<SkillNode> nodes = activeTree().nodes;
        for (int i = nodes.size() - 1; i >= 0; i--) {
            SkillNode node = nodes.get(i);
            int x = nodeScreenX(node);
            int y = nodeScreenY(node);
            if (mx >= x && mx <= x + NODE_W && my >= y && my <= y + NODE_H) {
                return node;
            }
        }
        return null;
    }

    private void addNewNode() {
        String id = workingTree.makeUniqueId("skill");
        SkillNode node = new SkillNode();
        node.id = id;
        node.name = "Skill " + workingTree.nodes.size();
        node.description = "Custom skill perk.";
        node.x = (int) Math.round(-panX);
        node.y = (int) Math.round(-panY);
        node.cost = 1;
        node.amount = 2.0;
        if (selectedId != null && workingTree.findNode(selectedId) != null) {
            node.prerequisites.add(selectedId);
        }
        workingTree.nodes.add(node);
        selectedId = id;
        dirty = true;
        updateButtonLabels();
        ClientSkillState.setStatus("Added node (click Save to keep).", false);
    }

    private void openNodeEditor() {
        if (selectedId == null || this.minecraft == null) return;
        SkillNode node = workingTree.findNode(selectedId);
        if (node == null) return;
        this.minecraft.setScreen(new NodeEditorScreen(this, node));
    }

    private void deleteSelected() {
        if (selectedId == null) return;
        String target = selectedId;
        workingTree.nodes.removeIf(n -> target.equals(n.id));
        for (SkillNode n : workingTree.nodes) {
            n.prerequisites.remove(target);
        }
        selectedId = null;
        linkMode = false;
        dirty = true;
        updateButtonLabels();
        ClientSkillState.setStatus("Deleted node (click Save to keep).", false);
    }

    private void saveToServer() {
        if (!ClientSkillState.canEdit()) {
            ClientSkillState.setStatus("Need OP (or singleplayer) to save.", true);
            return;
        }
        workingTree.validate();
        ModNetwork.sendToServer(new C2SSaveTreePacket(workingTree.toJson()));
        dirty = false;
        updateButtonLabels();
    }

    private void toggleLink(SkillNode child, SkillNode req) {
        if (child == null || req == null || child.id.equals(req.id)) return;
        if (child.prerequisites.contains(req.id)) {
            child.prerequisites.remove(req.id);
            ClientSkillState.setStatus("Unlinked " + req.name, false);
        } else {
            child.prerequisites.add(req.id);
            ClientSkillState.setStatus("Linked " + req.name + " -> " + child.name, false);
        }
        dirty = true;
        updateButtonLabels();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        int canvasBottom = this.height - currentFooterH();
        if (mouseY < HEADER_H || mouseY >= canvasBottom) {
            return false;
        }

        if (button == 1 || button == 2) {
            panning = true;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }

        if (button == 0) {
            SkillNode clicked = findNodeAt(mouseX, mouseY);
            if (editMode) {
                if (clicked == null) {
                    selectedId = null;
                    linkMode = false;
                    panning = true;
                    lastMouseX = mouseX;
                    lastMouseY = mouseY;
                    updateButtonLabels();
                    return true;
                }
                if (linkMode && selectedId != null && !selectedId.equals(clicked.id)) {
                    SkillNode selected = workingTree.findNode(selectedId);
                    toggleLink(selected, clicked);
                    return true;
                }
                long now = System.currentTimeMillis();
                if (clicked.id.equals(lastClickId) && (now - lastClickTime) < 350L) {
                    selectedId = clicked.id;
                    openNodeEditor();
                    return true;
                }
                lastClickTime = now;
                lastClickId = clicked.id;
                selectedId = clicked.id;
                draggingId = clicked.id;
                dragOffsetX = mouseX - (centerX() + clicked.x);
                dragOffsetY = mouseY - (centerY() + clicked.y);
                updateButtonLabels();
                return true;
            } else {
                if (clicked != null) {
                    ModNetwork.sendToServer(new C2SUnlockNodePacket(clicked.id));
                    return true;
                }
                panning = true;
                lastMouseX = mouseX;
                lastMouseY = mouseY;
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (editMode && draggingId != null) {
            SkillNode node = workingTree.findNode(draggingId);
            if (node != null) {
                node.x = (int) Math.round((mouseX - dragOffsetX) - centerX());
                node.y = (int) Math.round((mouseY - dragOffsetY) - centerY());
                dirty = true;
                updateButtonLabels();
                return true;
            }
        }
        if (panning) {
            panX += (mouseX - lastMouseX);
            panY += (mouseY - lastMouseY);
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingId = null;
        panning = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ClientKeybinds.OPEN_TREE.getKey().getType() == InputConstants.Type.KEYSYM
                && ClientKeybinds.OPEN_TREE.getKey().getValue() != InputConstants.UNKNOWN.getValue()
                && keyCode == ClientKeybinds.OPEN_TREE.getKey().getValue()) {
            this.onClose();
            return true;
        }
        if (editMode && selectedId != null && (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE)) {
            deleteSelected();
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
        // Dark background canvas
        g.fill(0, 0, this.width, this.height, 0xE813171D);

        int footerH = currentFooterH();
        int canvasBottom = this.height - footerH;
        SkillTreeData tree = activeTree();
        Set<String> unlocked = ClientSkillState.getUnlocked();
        SkillNode hovered = null;

        // Clip lines and skill boxes so they never overlap the top or bottom bars
        if (canvasBottom > HEADER_H) {
            g.enableScissor(0, HEADER_H, this.width, canvasBottom);
            try {
                // Draw prerequisite elbow lines
                for (SkillNode child : tree.nodes) {
                    int cx = centerX() + child.x;
                    int cy = centerY() + child.y;
                    for (String reqId : child.prerequisites) {
                        SkillNode req = tree.findNode(reqId);
                        if (req == null) continue;
                        int rx = centerX() + req.x;
                        int ry = centerY() + req.y;

                        int lineColor;
                        if (editMode && child.id.equals(selectedId)) {
                            lineColor = 0xFFFFD54F;
                        } else if (unlocked.contains(child.id) && unlocked.contains(req.id)) {
                            lineColor = 0xFF58D68D;
                        } else if (unlocked.contains(req.id)) {
                            lineColor = 0xFFFFC107;
                        } else {
                            lineColor = 0xFF4A5568;
                        }
                        drawElbowLine(g, rx, ry, cx, cy, lineColor);
                    }
                }

                // Draw skill node cards
                for (SkillNode node : tree.nodes) {
                    int x = nodeScreenX(node);
                    int y = nodeScreenY(node);
                    boolean isHovered = mouseY >= HEADER_H
                            && mouseY < canvasBottom
                            && mouseX >= x && mouseX <= x + NODE_W
                            && mouseY >= y && mouseY <= y + NODE_H;
                    if (isHovered) hovered = node;

                    boolean isUnlocked = unlocked.contains(node.id);
                    boolean canUnlock = !isUnlocked
                            && tree.arePrerequisitesMet(node, unlocked)
                            && ClientSkillState.getPoints() >= node.cost;
                    boolean isSelected = editMode && node.id.equals(selectedId);

                    int bg;
                    int border;
                    if (isUnlocked) {
                        bg = 0xFF1F3A2E;
                        border = 0xFF58D68D;
                    } else if (canUnlock) {
                        bg = 0xFF333020;
                        border = 0xFFFFD54F;
                    } else {
                        bg = 0xFF232933;
                        border = 0xFF5A6577;
                    }
                    if (isSelected) border = 0xFF64B5F6;
                    if (isHovered) bg += 0x00101010;

                    g.fill(x, y, x + NODE_W, y + NODE_H, bg);
                    drawOutline(g, x, y, NODE_W, NODE_H, border);

                    String title = this.font.plainSubstrByWidth(node.name, NODE_W - 6);
                    g.drawCenteredString(this.font, title, x + NODE_W / 2, y + 4,
                            isUnlocked ? 0xFF9DF2BE : 0xFFFFFFFF);

                    String perkLine = this.font.plainSubstrByWidth(
                            node.getPerk().formatAmount(node.amount), NODE_W - 6);
                    g.drawCenteredString(this.font, perkLine, x + NODE_W / 2, y + 14, 0xFFBDD7EE);

                    String rawCost = isUnlocked ? "UNLOCKED" : ("Cost: " + node.cost + " pt");
                    String costLine = this.font.plainSubstrByWidth(rawCost, NODE_W - 6);
                    int costColor = isUnlocked ? 0xFF58D68D : (canUnlock ? 0xFFFFD54F : 0xFF99A3B2);
                    g.drawCenteredString(this.font, costLine, x + NODE_W / 2, y + 23, costColor);
                }
            } finally {
                g.disableScissor();
            }
        }

        // Top bar
        g.fill(0, 0, this.width, HEADER_H, 0xFF1C222B);
        g.fill(0, HEADER_H - 1, this.width, HEADER_H, 0xFF394454);
        g.drawString(this.font, "Skill Tree", 10, 11, 0xFFFFFFFF, true);
        g.drawString(this.font, "Points: " + ClientSkillState.getPoints(), 84, 11, 0xFFFFD54F, true);

        // Bottom bar (hint text sits inside this bar, never on top of skill boxes)
        g.fill(0, canvasBottom, this.width, this.height, 0xFF1C222B);
        g.fill(0, canvasBottom, this.width, canvasBottom + 1, 0xFF394454);

        String status = ClientSkillState.getActiveStatus();
        if (editMode) {
            if (!status.isEmpty()) {
                g.drawCenteredString(this.font, status, this.width / 2, this.height - 38,
                        ClientSkillState.isStatusError() ? 0xFFFF6B6B : 0xFF69F0AE);
            } else {
                String hint = linkMode
                        ? "Click another skill to link/unlink"
                        : "Drag nodes to move • Double-click to edit";
                g.drawCenteredString(this.font, hint, this.width / 2, this.height - 38, 0xFFCFD8DC);
            }
        } else {
            if (!status.isEmpty()) {
                g.drawCenteredString(this.font, status, this.width / 2, this.height - 15,
                        ClientSkillState.isStatusError() ? 0xFFFF6B6B : 0xFF69F0AE);
            } else {
                g.drawCenteredString(this.font, "Click a skill to unlock • Drag background to pan",
                        this.width / 2, this.height - 15, 0xFF9AA5B1);
            }
        }

        super.render(g, mouseX, mouseY, partialTick);

        if (hovered != null && !editMode) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.literal(hovered.name).withStyle(ChatFormatting.BOLD, ChatFormatting.WHITE));
            if (!hovered.description.isEmpty()) {
                lines.add(Component.literal(hovered.description).withStyle(ChatFormatting.GRAY));
            }
            lines.add(Component.literal(hovered.getPerk().formatAmount(hovered.amount))
                    .withStyle(ChatFormatting.AQUA));
            if (unlocked.contains(hovered.id)) {
                lines.add(Component.literal("Unlocked").withStyle(ChatFormatting.GREEN));
            } else if (!tree.arePrerequisitesMet(hovered, unlocked)) {
                lines.add(Component.literal("Locked: unlock linked skill first").withStyle(ChatFormatting.RED));
            } else if (ClientSkillState.getPoints() < hovered.cost) {
                lines.add(Component.literal("Cost: " + hovered.cost + " pt (need more points)")
                        .withStyle(ChatFormatting.GOLD));
            } else {
                lines.add(Component.literal("Click to unlock (" + hovered.cost + " pt)")
                        .withStyle(ChatFormatting.YELLOW));
            }
            g.renderComponentTooltip(this.font, lines, mouseX, mouseY);
        }
    }

    private static void drawElbowLine(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        int midY = (y1 + y2) / 2;
        g.fill(x1 - 1, Math.min(y1, midY), x1 + 1, Math.max(y1, midY) + 1, color);
        g.fill(Math.min(x1, x2), midY - 1, Math.max(x1, x2) + 1, midY + 1, color);
        g.fill(x2 - 1, Math.min(midY, y2), x2 + 1, Math.max(midY, y2) + 1, color);
    }

    private static void drawOutline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }
}
