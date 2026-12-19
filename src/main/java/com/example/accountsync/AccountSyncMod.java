package com.example.accountsync;

import com.example.accountsync.auth.AuthManager;
import com.example.accountsync.event.PlayerEventHandler;
import com.example.accountsync.network.ModNetwork;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(AccountSyncMod.MOD_ID)
public class AccountSyncMod {
    public static final String MOD_ID = "accountsync";

    public AccountSyncMod() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        // 注册网络通道
        ModNetwork.register();
        // 注册事件监听
        MinecraftForge.EVENT_BUS.register(new PlayerEventHandler());
        // 初始化认证管理器（含数据库）
        AuthManager.init();
    }
}
