package com.customskilltree.effect;

import com.customskilltree.capability.PlayerSkillData;
import com.customskilltree.capability.SkillTreeCapabilities;
import com.customskilltree.data.SkillNode;
import com.customskilltree.data.SkillPerk;
import com.customskilltree.data.SkillTreeData;
import com.customskilltree.data.SkillTreeStorage;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.EnumMap;
import java.util.Map;

public final class SkillEffectHelper {
    private SkillEffectHelper() {}

    public static boolean canEdit(ServerPlayer player) {
        if (player.hasPermissions(2)) return true;
        MinecraftServer server = player.getServer();
        return server != null && server.isSingleplayerOwner(player.getGameProfile());
    }

    public static void applyPerks(ServerPlayer player) {
        player.getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(data -> applyPerks(player, data));
    }

    public static void applyPerks(ServerPlayer player, PlayerSkillData data) {
        SkillTreeData tree = SkillTreeStorage.get();
        Map<SkillPerk, Double> totals = new EnumMap<>(SkillPerk.class);

        for (String nodeId : data.getUnlocked()) {
            SkillNode node = tree.findNode(nodeId);
            if (node == null) continue;
            SkillPerk perk = node.getPerk();
            totals.merge(perk, node.amount, Double::sum);
        }

        for (SkillPerk perk : SkillPerk.values()) {
            AttributeInstance attr = player.getAttribute(perk.getAttribute());
            if (attr == null) continue;
            attr.removeModifier(perk.getModifierUuid());
            double amount = totals.getOrDefault(perk, 0.0);
            if (Math.abs(amount) > 0.0001) {
                attr.addPermanentModifier(new AttributeModifier(
                        perk.getModifierUuid(),
                        "Custom Skill Tree: " + perk.getDisplayName(),
                        amount,
                        perk.getOperation()
                ));
            }
        }

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    public static int resetSkills(ServerPlayer player) {
        final int[] refunded = {0};
        player.getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(data -> {
            SkillTreeData tree = SkillTreeStorage.get();
            for (String nodeId : data.getUnlocked()) {
                SkillNode node = tree.findNode(nodeId);
                if (node != null) {
                    refunded[0] += node.cost;
                }
            }
            data.clearUnlocked();
            data.addPoints(refunded[0]);
            applyPerks(player, data);
        });
        return refunded[0];
    }
}
