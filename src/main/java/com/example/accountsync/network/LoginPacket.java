package com.example.accountsync.network;

import com.example.accountsync.auth.AuthManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 客户端 -> 服务端：提交登录 */
public record LoginPacket(String username, String password) {
    public static void encode(LoginPacket pkt, FriendlyByteBuf buf) {
        buf.writeUtf(pkt.username);
        buf.writeUtf(pkt.password);
    }

    public static LoginPacket decode(FriendlyByteBuf buf) {
        return new LoginPacket(buf.readUtf(), buf.readUtf());
    }

    public static void handle(LoginPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player != null) {
                AuthManager.handleLogin(player, pkt.username, pkt.password);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
