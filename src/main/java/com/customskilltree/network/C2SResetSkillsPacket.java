package com.customskilltree.network;

import com.customskilltree.effect.SkillEffectHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SResetSkillsPacket {
    public C2SResetSkillsPacket() {}

    public static void encode(C2SResetSkillsPacket msg, FriendlyByteBuf buf) {}

    public static C2SResetSkillsPacket decode(FriendlyByteBuf buf) {
        return new C2SResetSkillsPacket();
    }

    public static void handle(C2SResetSkillsPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            int refunded = SkillEffectHelper.resetSkills(player);
            ModNetwork.sendProgress(player);
            ModNetwork.sendStatus(player, "Reset skills (+ " + refunded + " pts).", false);
        });
        context.setPacketHandled(true);
    }
}
