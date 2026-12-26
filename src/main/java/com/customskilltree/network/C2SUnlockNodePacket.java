package com.customskilltree.network;

import com.customskilltree.capability.SkillTreeCapabilities;
import com.customskilltree.data.SkillNode;
import com.customskilltree.data.SkillTreeData;
import com.customskilltree.data.SkillTreeStorage;
import com.customskilltree.effect.SkillEffectHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SUnlockNodePacket {
    private final String nodeId;

    public C2SUnlockNodePacket(String nodeId) {
        this.nodeId = nodeId;
    }

    public static void encode(C2SUnlockNodePacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.nodeId, 128);
    }

    public static C2SUnlockNodePacket decode(FriendlyByteBuf buf) {
        return new C2SUnlockNodePacket(buf.readUtf(128));
    }

    public static void handle(C2SUnlockNodePacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            player.getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(data -> {
                SkillTreeData tree = SkillTreeStorage.get();
                SkillNode node = tree.findNode(msg.nodeId);
                if (node == null) {
                    ModNetwork.sendStatus(player, "Skill not found.", true);
                    return;
                }
                if (data.hasUnlocked(node.id)) {
                    return;
                }
                if (!tree.arePrerequisitesMet(node, data.getUnlocked())) {
                    ModNetwork.sendStatus(player, "Unlock the linked skill first.", true);
                    return;
                }
                if (data.getPoints() < node.cost) {
                    ModNetwork.sendStatus(player, "Not enough skill points.", true);
                    return;
                }
                data.addPoints(-node.cost);
                data.unlock(node.id);
                SkillEffectHelper.applyPerks(player, data);
                ModNetwork.sendProgress(player, data);
                ModNetwork.sendStatus(player, "Unlocked: " + node.name, false);
            });
        });
        context.setPacketHandled(true);
    }
}
