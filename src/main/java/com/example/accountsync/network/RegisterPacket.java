package com.example.accountsync.network;

import com.example.accountsync.auth.AuthManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 客户端 -> 服务端：提交注册 */
public record RegisterPacket(String username, String password) {
    public static void encode(RegisterPacket pkt, FriendlyByteBuf buf) {
        buf.writeUtf(pkt.username);
        buf.writeUtf(pkt.password);
    }

    public static RegisterPacket decode(FriendlyByteBuf buf) {
        return new RegisterPacket(buf.readUtf(), buf.readUtf());
    }

    public static void handle(RegisterPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                AuthManager.handleRegister(player, pkt.username, pkt.password);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
