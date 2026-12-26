package com.customskilltree.network;

import com.customskilltree.client.ClientPacketHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class S2CStatusPacket {
    private final String message;
    private final boolean error;

    public S2CStatusPacket(String message, boolean error) {
        this.message = message;
        this.error = error;
    }

    public static void encode(S2CStatusPacket msg, FriendlyByteBuf buf) {
        buf.writeUtf(msg.message, 512);
        buf.writeBoolean(msg.error);
    }

    public static S2CStatusPacket decode(FriendlyByteBuf buf) {
        return new S2CStatusPacket(buf.readUtf(512), buf.readBoolean());
    }

    public static void handle(S2CStatusPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> ClientPacketHandler.onStatus(msg.message, msg.error)
        ));
        context.setPacketHandled(true);
    }
}
