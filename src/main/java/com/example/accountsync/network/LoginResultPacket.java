package com.example.accountsync.network;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** 服务端 -> 客户端：登录/注册结果，成功则关闭界面 */
public record LoginResultPacket(boolean success, String message) {
    public static void encode(LoginResultPacket pkt, FriendlyByteBuf buf) {
        buf.writeBoolean(pkt.success);
        buf.writeUtf(pkt.message);
    }

    public static LoginResultPacket decode(FriendlyByteBuf buf) {
        return new LoginResultPacket(buf.readBoolean(), buf.readUtf());
    }

    public static void handle(LoginResultPacket pkt, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (pkt.success) {
                // 登录成功：关闭界面回到游戏
                if (mc.screen instanceof com.example.accountsync.screen.LoginScreen) {
                    mc.setScreen(null);
                }
            }
            if (mc.player != null) {
                mc.player.displayClientMessage(
                        net.minecraft.network.chat.Component.literal(pkt.message), false);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
