package com.customskilltree.network;

import com.customskilltree.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CSyncTreePacket {
    private static final int MAX_JSON_LENGTH = 262144;
    private final String treeJson;
    private final boolean canEdit;

    public S2CSyncTreePacket(String treeJson, boolean canEdit) {
        this.treeJson = treeJson;
        this.canEdit = canEdit;
    }

    public static void encode(S2CSyncTreePacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.treeJson, MAX_JSON_LENGTH);
        buf.writeBoolean(msg.canEdit);
    }

    public static S2CSyncTreePacket decode(FriendlyByteBuf buf) {
        return new S2CSyncTreePacket(buf.readUtf(MAX_JSON_LENGTH), buf.readBoolean());
    }

    public static void handle(S2CSyncTreePacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> ClientPacketHandler.onSyncTree(msg.treeJson, msg.canEdit)
        ));
        context.setPacketHandled(true);
    }
}
