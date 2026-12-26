package com.customskilltree.data;

import java.util.ArrayList;
import java.util.List;

public class SkillNode {
    public String id = "new_skill";
    public String name = "New Skill";
    public String description = "Boosts your stats.";
    public int x = 0;
    public int y = 0;
    public int cost = 1;
    public String perk = SkillPerk.MAX_HEALTH.name();
    public double amount = 2.0;
    public List<String> prerequisites = new ArrayList<>();

    public SkillNode() {}

    public SkillNode(String id, String name, String description, int x, int y,
                     int cost, SkillPerk perk, double amount, List<String> prerequisites) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.x = x;
        this.y = y;
        this.cost = cost;
        this.perk = perk.name();
        this.amount = amount;
        this.prerequisites = new ArrayList<>(prerequisites);
    }

    public SkillPerk getPerk() {
        return SkillPerk.byName(perk);
    }

    public SkillNode copy() {
        return new SkillNode(
                id,
                name,
                description,
                x,
                y,
                cost,
                getPerk(),
                amount,
                prerequisites == null ? List.of() : prerequisites
        );
    }
}
