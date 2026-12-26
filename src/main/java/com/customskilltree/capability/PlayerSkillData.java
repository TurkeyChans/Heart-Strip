package com.customskilltree.capability;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class PlayerSkillData {
    private boolean initialized = false;
    private int points = 0;
    private int highestLevel = 0;
    private final Set<String> unlocked = new HashSet<>();

    public boolean isInitialized() {
        return initialized;
    }

    public void markInitialized(int startingPoints) {
        if (!initialized) {
            initialized = true;
            points = Math.max(0, startingPoints);
        }
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = Math.max(0, points);
    }

    public void addPoints(int amount) {
        this.points = Math.max(0, this.points + amount);
    }

    public int getHighestLevel() {
        return highestLevel;
    }

    public void setHighestLevel(int highestLevel) {
        this.highestLevel = Math.max(0, highestLevel);
    }

    public Set<String> getUnlocked() {
        return Collections.unmodifiableSet(unlocked);
    }

    public boolean hasUnlocked(String nodeId) {
        return unlocked.contains(nodeId);
    }

    public void unlock(String nodeId) {
        unlocked.add(nodeId);
    }

    public void clearUnlocked() {
        unlocked.clear();
    }

    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("initialized", initialized);
        tag.putInt("points", points);
        tag.putInt("highestLevel", highestLevel);

        ListTag list = new ListTag();
        for (String id : unlocked) {
            list.add(StringTag.valueOf(id));
        }
        tag.put("unlocked", list);
        return tag;
    }

    public void deserializeNBT(CompoundTag tag) {
        initialized = tag.getBoolean("initialized");
        points = Math.max(0, tag.getInt("points"));
        highestLevel = Math.max(0, tag.getInt("highestLevel"));
        unlocked.clear();
        ListTag list = tag.getList("unlocked", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            unlocked.add(list.getString(i));
        }
    }

    public void copyFrom(PlayerSkillData other) {
        deserializeNBT(other.serializeNBT());
    }
}
