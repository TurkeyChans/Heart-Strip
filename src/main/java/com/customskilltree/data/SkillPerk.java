package com.customskilltree.data;

import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

public enum SkillPerk {
    MAX_HEALTH("Max Health", "HP", Attributes.MAX_HEALTH, AttributeModifier.Operation.ADDITION, false),
    ATTACK_DAMAGE("Attack Damage", "DMG", Attributes.ATTACK_DAMAGE, AttributeModifier.Operation.ADDITION, false),
    ARMOR("Armor", "ARM", Attributes.ARMOR, AttributeModifier.Operation.ADDITION, false),
    MOVEMENT_SPEED("Move Speed", "SPD", Attributes.MOVEMENT_SPEED, AttributeModifier.Operation.MULTIPLY_TOTAL, true),
    ATTACK_SPEED("Attack Speed", "ATK SPD", Attributes.ATTACK_SPEED, AttributeModifier.Operation.MULTIPLY_TOTAL, true);

    private final String displayName;
    private final String shortLabel;
    private final Attribute attribute;
    private final AttributeModifier.Operation operation;
    private final boolean percent;
    private final UUID modifierUuid;

    SkillPerk(String displayName, String shortLabel, Attribute attribute,
              AttributeModifier.Operation operation, boolean percent) {
        this.displayName = displayName;
        this.shortLabel = shortLabel;
        this.attribute = attribute;
        this.operation = operation;
        this.percent = percent;
        this.modifierUuid = UUID.nameUUIDFromBytes(
                ("customskilltree:perk:" + name()).getBytes(StandardCharsets.UTF_8));
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getShortLabel() {
        return shortLabel;
    }

    public Attribute getAttribute() {
        return attribute;
    }

    public AttributeModifier.Operation getOperation() {
        return operation;
    }

    public boolean isPercent() {
        return percent;
    }

    public UUID getModifierUuid() {
        return modifierUuid;
    }

    public String formatAmount(double amount) {
        String sign = amount >= 0 ? "+" : "";
        if (percent) {
            int pct = (int) Math.round(amount * 100.0);
            return sign + pct + "% " + shortLabel;
        }
        if (Math.abs(amount - Math.rint(amount)) < 0.001) {
            return sign + ((int) Math.rint(amount)) + " " + shortLabel;
        }
        return String.format(Locale.ROOT, "%s%.1f %s", sign, amount, shortLabel);
    }

    public SkillPerk next() {
        SkillPerk[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public static SkillPerk byName(String name) {
        if (name == null) return MAX_HEALTH;
        for (SkillPerk perk : values()) {
            if (perk.name().equalsIgnoreCase(name)) {
                return perk;
            }
        }
        return MAX_HEALTH;
    }
}
