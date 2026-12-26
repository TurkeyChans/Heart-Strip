package com.customskilltree.network;

import com.customskilltree.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class S2CSyncProgressPacket {
    private final int points;
    private final List<String> unlocked;

    public S2CSyncProgressPacket(int points, List<String> unlocked) {
        this.points = points;
        this.unlocked = unlocked;
    }

    public static void encode(S2CSyncProgressPacket msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.points);
        buf.writeInt(msg.unlocked.size());
        for (String id : msg.unlocked) {
            buf.writeUtf(id, 128);
        }
    }

    public static S2CSyncProgressPacket decode(FriendlyByteBuf buf) {
        int points = buf.readInt();
        int count = Math.max(0, Math.min(buf.readInt(), 4096));
        List<String> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(buf.readUtf(128));
        }
        return new S2CSyncProgressPacket(points, list);
    }

    public static void handle(S2CSyncProgressPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> ClientPacketHandler.onSyncProgress(msg.points, msg.unlocked)
        ));
        context.setPacketHandled(true);
    }
}
