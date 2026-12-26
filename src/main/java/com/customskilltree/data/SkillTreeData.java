package com.customskilltree.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SkillTreeData {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public int startingPoints = 1;
    public int levelsPerPoint = 1;
    public List<SkillNode> nodes = new ArrayList<>();

    public static SkillTreeData createDefault() {
        SkillTreeData data = new SkillTreeData();
        data.startingPoints = 1;
        data.levelsPerPoint = 1;
        data.nodes = new ArrayList<>(List.of(
                new SkillNode(
                        "vitality",
                        "Vitality",
                        "Adds 2 extra hearts.",
                        0, -52, 1,
                        SkillPerk.MAX_HEALTH, 4.0,
                        List.of()
                ),
                new SkillNode(
                        "swift_step",
                        "Swift Step",
                        "Move 10% faster.",
                        -102, 0, 1,
                        SkillPerk.MOVEMENT_SPEED, 0.10,
                        List.of("vitality")
                ),
                new SkillNode(
                        "iron_skin",
                        "Iron Skin",
                        "Adds 2 armor points.",
                        102, 0, 1,
                        SkillPerk.ARMOR, 2.0,
                        List.of("vitality")
                ),
                new SkillNode(
                        "power_strike",
                        "Power Strike",
                        "Adds 2 attack damage.",
                        -102, 52, 2,
                        SkillPerk.ATTACK_DAMAGE, 2.0,
                        List.of("swift_step")
                ),
                new SkillNode(
                        "quick_blade",
                        "Quick Blade",
                        "Swing 15% faster.",
                        102, 52, 2,
                        SkillPerk.ATTACK_SPEED, 0.15,
                        List.of("iron_skin")
                )
        ));
        return data;
    }

    public SkillNode findNode(String id) {
        if (id == null) return null;
        for (SkillNode node : nodes) {
            if (id.equals(node.id)) return node;
        }
        return null;
    }

    public boolean arePrerequisitesMet(SkillNode node, Set<String> unlocked) {
        if (node == null || node.prerequisites == null) return true;
        for (String req : node.prerequisites) {
            if (findNode(req) != null && !unlocked.contains(req)) {
                return false;
            }
        }
        return true;
    }

    public String makeUniqueId(String base) {
        int i = 1;
        while (findNode(base + "_" + i) != null) {
            i++;
        }
        return base + "_" + i;
    }

    public void validate() {
        if (startingPoints < 0) startingPoints = 0;
        if (levelsPerPoint < 1) levelsPerPoint = 1;
        if (nodes == null) nodes = new ArrayList<>();

        Set<String> seenIds = new HashSet<>();
        List<SkillNode> clean = new ArrayList<>();
        for (SkillNode node : nodes) {
            if (node == null) continue;
            if (node.id == null || node.id.isBlank()) {
                node.id = "skill_" + (clean.size() + 1);
            }
            node.id = node.id.trim().toLowerCase().replace(' ', '_');
            if (!seenIds.add(node.id)) continue;
            if (node.name == null || node.name.isBlank()) node.name = node.id;
            if (node.description == null) node.description = "";
            if (node.cost < 1) node.cost = 1;
            node.perk = SkillPerk.byName(node.perk).name();
            if (!Double.isFinite(node.amount)) node.amount = 0.0;
            if (node.prerequisites == null) node.prerequisites = new ArrayList<>();
            clean.add(node);
        }
        nodes = clean;

        // Remove self-links and links to deleted nodes
        for (SkillNode node : nodes) {
            List<String> validReqs = new ArrayList<>();
            for (String req : node.prerequisites) {
                if (req != null && !req.equals(node.id) && seenIds.contains(req) && !validReqs.contains(req)) {
                    validReqs.add(req);
                }
            }
            node.prerequisites = validReqs;
        }
    }

    public SkillTreeData copy() {
        SkillTreeData copy = new SkillTreeData();
        copy.startingPoints = this.startingPoints;
        copy.levelsPerPoint = this.levelsPerPoint;
        copy.nodes = new ArrayList<>();
        for (SkillNode node : this.nodes) {
            copy.nodes.add(node.copy());
        }
        return copy;
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    public static SkillTreeData fromJson(String json) {
        if (json == null || json.isBlank()) {
            return createDefault();
        }
        SkillTreeData parsed = GSON.fromJson(json, SkillTreeData.class);
        if (parsed == null) {
            return createDefault();
        }
        parsed.validate();
        return parsed;
    }
}
