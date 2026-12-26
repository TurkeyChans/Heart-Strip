package com.customskilltree.network;

import com.customskilltree.CustomSkillTreeMod;
import com.customskilltree.capability.PlayerSkillData;
import com.customskilltree.capability.SkillTreeCapabilities;
import com.customskilltree.data.SkillTreeStorage;
import com.customskilltree.effect.SkillEffectHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;

public final class ModNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CustomSkillTreeMod.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    private static boolean registered = false;

    private ModNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        int id = 0;

        CHANNEL.registerMessage(id++, C2SUnlockNodePacket.class,
                C2SUnlockNodePacket::encode, C2SUnlockNodePacket::decode, C2SUnlockNodePacket::handle);
        CHANNEL.registerMessage(id++, C2SResetSkillsPacket.class,
                C2SResetSkillsPacket::encode, C2SResetSkillsPacket::decode, C2SResetSkillsPacket::handle);
        CHANNEL.registerMessage(id++, C2SSaveTreePacket.class,
                C2SSaveTreePacket::encode, C2SSaveTreePacket::decode, C2SSaveTreePacket::handle);

        CHANNEL.registerMessage(id++, S2CSyncTreePacket.class,
                S2CSyncTreePacket::encode, S2CSyncTreePacket::decode, S2CSyncTreePacket::handle);
        CHANNEL.registerMessage(id++, S2CSyncProgressPacket.class,
                S2CSyncProgressPacket::encode, S2CSyncProgressPacket::decode, S2CSyncProgressPacket::handle);
        CHANNEL.registerMessage(id++, S2CStatusPacket.class,
                S2CStatusPacket::encode, S2CStatusPacket::decode, S2CStatusPacket::handle);
    }

    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendTree(ServerPlayer player) {
        String json = SkillTreeStorage.get().toJson();
        boolean canEdit = SkillEffectHelper.canEdit(player);
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new S2CSyncTreePacket(json, canEdit));
    }

    public static void sendTreeToAll(MinecraftServer server) {
        String json = SkillTreeStorage.get().toJson();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            boolean canEdit = SkillEffectHelper.canEdit(player);
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new S2CSyncTreePacket(json, canEdit));
        }
    }

    public static void sendProgress(ServerPlayer player) {
        player.getCapability(SkillTreeCapabilities.SKILL_DATA).ifPresent(data -> sendProgress(player, data));
    }

    public static void sendProgress(ServerPlayer player, PlayerSkillData data) {
        CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new S2CSyncProgressPacket(data.getPoints(), new ArrayList<>(data.getUnlocked()))
        );
    }

    public static void sendStatus(ServerPlayer player, String message, boolean error) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new S2CStatusPacket(message, error));
    }
}
