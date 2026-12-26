package com.customskilltree.network;

import com.customskilltree.data.SkillTreeData;
import com.customskilltree.data.SkillTreeStorage;
import com.customskilltree.effect.SkillEffectHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SSaveTreePacket {
    private static final int MAX_JSON_LENGTH = 262144;
    private final String treeJson;

    public C2SSaveTreePacket(String treeJson) {
        this.treeJson = treeJson;
    }

    public static void encode(C2SSaveTreePacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.treeJson, MAX_JSON_LENGTH);
    }

    public static C2SSaveTreePacket decode(FriendlyByteBuf buf) {
        return new C2SSaveTreePacket(buf.readUtf(MAX_JSON_LENGTH));
    }

    public static void handle(C2SSaveTreePacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            if (!SkillEffectHelper.canEdit(player)) {
                ModNetwork.sendStatus(player, "Only OP or singleplayer owner can save.", true);
                return;
            }
            try {
                SkillTreeData data = SkillTreeData.fromJson(msg.treeJson);
                if (!SkillTreeStorage.save(data)) {
                    ModNetwork.sendStatus(player, "Could not write trees.json.", true);
                    return;
                }
                MinecraftServer server = player.getServer();
                if (server != null) {
                    for (ServerPlayer online : server.getPlayerList().getPlayers()) {
                        SkillEffectHelper.applyPerks(online);
                    }
                    ModNetwork.sendTreeToAll(server);
                }
                ModNetwork.sendStatus(player, "Saved to config/customskilltree/trees.json", false);
            } catch (Exception e) {
                ModNetwork.sendStatus(player, "Save failed: bad JSON data.", true);
            }
        });
        context.setPacketHandled(true);
    }
}
