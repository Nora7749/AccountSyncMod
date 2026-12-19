package com.example.accountsync.auth;

import com.example.accountsync.AccountSyncMod;
import com.example.accountsync.network.LoginResultPacket;
import com.example.accountsync.network.ModNetwork;
import com.example.accountsync.network.OpenLoginScreenPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class AuthManager {
    // 账号 -> 密码哈希
    private static final Map<String, String> accounts = new ConcurrentHashMap<>();
    // 账号 -> 盐
    private static final Map<String, String> salts = new ConcurrentHashMap<>();
    // 玩家UUID -> 已登录账号
    private static final Map<UUID, String> loggedIn = new ConcurrentHashMap<>();
    // 未认证玩家
    private static final Set<UUID> unauthenticated = ConcurrentHashMap.newKeySet();

    private static Path dataFile;

    public static void init() {
        // 先初始化数据库
        PlayerDataStore.init();
        // 加载账号表
        dataFile = Path.of("config", AccountSyncMod.MOD_ID, "accounts.dat");
        loadAccounts();
    }

    /** 玩家进入：冻结并让其打开登录界面 */
    public static void onPlayerJoin(ServerPlayer player) {
        unauthenticated.add(player.getUUID());
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new OpenLoginScreenPacket(true));
    }

    /** 处理登录 */
    public static void handleLogin(ServerPlayer player, String username, String password) {
        String storedHash = accounts.get(username);
        String salt = salts.get(username);
        if (storedHash == null || salt == null) {
            result(player, false, "§c账号不存在，请先注册");
            return;
        }
        if (!hash(password, salt).equals(storedHash)) {
            result(player, false, "§c密码错误");
            return;
        }
        // 先备份当前UUID数据，再加载账号数据
        PlayerDataStore.savePlayerData(player, "uuid_" + player.getUUID());
        PlayerDataStore.loadPlayerData(player, username);
        unauthenticated.remove(player.getUUID());
        loggedIn.put(player.getUUID(), username);
        result(player, true, "§a登录成功！欢迎回来，" + username);
    }

    /** 处理注册 */
    public static void handleRegister(ServerPlayer player, String username, String password) {
        if (accounts.containsKey(username)) {
            result(player, false, "§c账号已存在");
            return;
        }
        String salt = generateSalt();
        accounts.put(username, hash(password, salt));
        salts.put(username, salt);
        saveAccounts();
        // 注册即登录，并把当前数据绑定到账号
        PlayerDataStore.savePlayerData(player, username);
        unauthenticated.remove(player.getUUID());
        loggedIn.put(player.getUUID(), username);
        result(player, true, "§a注册成功！数据已绑定到账号 " + username);
    }

    /** 玩家离开：保存数据 */
    public static void onPlayerLeave(ServerPlayer player) {
        String account = loggedIn.get(player.getUUID());
        if (account != null) {
            PlayerDataStore.savePlayerData(player, account);
            PlayerDataStore.savePlayerData(player, "uuid_" + player.getUUID());
        }
        loggedIn.remove(player.getUUID());
        unauthenticated.remove(player.getUUID());
    }

    public static boolean isAuthenticated(UUID uuid) {
        return !unauthenticated.contains(uuid);
    }

    private static void result(ServerPlayer player, boolean success, String msg) {
        ModNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new LoginResultPacket(success, msg));
        player.sendSystemMessage(Component.literal(msg));
    }

    // ===== 密码哈希：SHA-256 + 盐 =====
    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt.getBytes());
            byte[] bytes = md.digest(password.getBytes());
            return Base64.getEncoder().encodeToString(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    // ===== 账号表持久化（config 目录，简单键值对）=====
    @SuppressWarnings("ResultOfMethodCallIgnored")
    private static void saveAccounts() {
        try {
            Files.createDirectories(dataFile.getParent());
            try (PrintWriter pw = new PrintWriter(new FileWriter(dataFile.toFile()))) {
                for (String user : accounts.keySet()) {
                    // 格式：user|hash|salt
                    pw.println(user + "|" + accounts.get(user) + "|" + salts.get(user));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void loadAccounts() {
        if (dataFile == null || !Files.exists(dataFile)) return;
        try (BufferedReader br = Files.newBufferedReader(dataFile)) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 3) {
                    accounts.put(parts[0], parts[1]);
                    salts.put(parts[0], parts[2]);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
