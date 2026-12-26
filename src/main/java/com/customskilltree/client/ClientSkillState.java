package com.customskilltree.client;

import com.customskilltree.data.SkillTreeData;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class ClientSkillState {
    private static SkillTreeData tree = SkillTreeData.createDefault();
    private static int points = 0;
    private static Set<String> unlocked = new HashSet<>();
    private static boolean canEdit = false;

    private static String statusMessage = "";
    private static boolean statusError = false;
    private static long statusUntil = 0L;

    private ClientSkillState() {}

    public static SkillTreeData getTree() {
        return tree;
    }

    public static void setTree(SkillTreeData newTree, boolean editAllowed) {
        tree = newTree == null ? SkillTreeData.createDefault() : newTree;
        canEdit = editAllowed;
    }

    public static int getPoints() {
        return points;
    }

    public static Set<String> getUnlocked() {
        return Collections.unmodifiableSet(unlocked);
    }

    public static boolean isUnlocked(String id) {
        return unlocked.contains(id);
    }

    public static void setProgress(int newPoints, List<String> newUnlocked) {
        points = Math.max(0, newPoints);
        unlocked = new HashSet<>(newUnlocked);
    }

    public static boolean canEdit() {
        return canEdit;
    }

    public static void setStatus(String message, boolean error) {
        statusMessage = message == null ? "" : message;
        statusError = error;
        statusUntil = System.currentTimeMillis() + 3500L;
    }

    public static String getActiveStatus() {
        if (System.currentTimeMillis() > statusUntil) return "";
        return statusMessage;
    }

    public static boolean isStatusError() {
        return statusError;
    }
}
