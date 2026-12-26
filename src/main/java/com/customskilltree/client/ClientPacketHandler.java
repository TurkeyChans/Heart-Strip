package com.customskilltree.client;

import com.customskilltree.client.gui.SkillTreeScreen;
import com.customskilltree.data.SkillTreeData;
import net.minecraft.client.Minecraft;

import java.util.List;

public final class ClientPacketHandler {
    private ClientPacketHandler() {}

    public static void onSyncTree(String treeJson, boolean canEdit) {
        SkillTreeData data = SkillTreeData.fromJson(treeJson);
        ClientSkillState.setTree(data, canEdit);
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof SkillTreeScreen screen) {
            screen.onServerTreeSynced();
        }
    }

    public static void onSyncProgress(int points, List<String> unlocked) {
        ClientSkillState.setProgress(points, unlocked);
    }

    public static void onStatus(String message, boolean error) {
        ClientSkillState.setStatus(message, error);
    }
}
