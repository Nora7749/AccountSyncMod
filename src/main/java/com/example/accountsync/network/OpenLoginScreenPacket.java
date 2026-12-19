package com.example.accountsync.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 服务端 -> 客户端：命令客户端打开登录界面 */
public record OpenLoginScreenPacket(boolean showLogin) {
    public static void encode(OpenLoginScreenPacket pkt, FriendlyByteBuf buf) {
        buf.writeBoolean(pkt.showLogin);
    }

    public static OpenLoginScreenPacket decode(FriendlyByteBuf buf) {
        return new OpenLoginScreenPacket(buf.readBoolean());
    }

    public static void handle(OpenLoginScreenPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            // 仅客户端执行
            net.minecraft.client.Minecraft.getInstance()
                    .setScreen(new com.example.accountsync.screen.LoginScreen());
        });
        ctx.get().setPacketHandled(true);
    }
}
