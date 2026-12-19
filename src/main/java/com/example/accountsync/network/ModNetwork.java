package com.example.accountsync.network;

import com.example.accountsync.AccountSyncMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModNetwork {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AccountSyncMod.MOD_ID, "main"),
            () -> VERSION,
            VERSION::equals,
            VERSION::equals
    );

    public static void register() {
        int id = 0;
        CHANNEL.registerMessage(id++, OpenLoginScreenPacket.class,
                OpenLoginScreenPacket::encode, OpenLoginScreenPacket::decode, OpenLoginScreenPacket::handle);
        CHANNEL.registerMessage(id++, LoginPacket.class,
                LoginPacket::encode, LoginPacket::decode, LoginPacket::handle);
        CHANNEL.registerMessage(id++, RegisterPacket.class,
                RegisterPacket::encode, RegisterPacket::decode, RegisterPacket::handle);
        CHANNEL.registerMessage(id++, LoginResultPacket.class,
                LoginResultPacket::encode, LoginResultPacket::decode, LoginResultPacket::handle);
    }
}
