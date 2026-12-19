package com.example.accountsync.auth;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.level.ServerPlayer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 玩家数据存取（SQLite）。
 * 以“账号名”为 key 存储 NBT，登录时按账号名读取并覆盖当前玩家，
 * 从而实现更换 MC 玩家ID 后数据不丢失。
 */
public class PlayerDataStore {
    private static Connection conn;

    public static void init() {
        try {
            // 数据库文件生成在服务器/游戏根目录：playerdata_accountsync.db
            conn = DriverManager.getConnection("jdbc:sqlite:playerdata_accountsync.db");
            conn.createStatement().execute(
                    "CREATE TABLE IF NOT EXISTS player_data (" +
                            "  key TEXT PRIMARY KEY," +
                            "  data BLOB," +
                            "  last_updated TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                            ")"
            );
            System.out.println("[AccountSync] SQLite 数据库初始化成功");
        } catch (Exception e) {
            System.err.println("[AccountSync] 数据库初始化失败！");
            e.printStackTrace();
        }
    }

    /** 保存玩家数据（key 为账号名；也可用 UUID 做本地备份） */
    public static void savePlayerData(ServerPlayer player, String key) {
        if (conn == null) return;
        try {
            CompoundTag tag = new CompoundTag();
            player.getInventory().save(tag);
            player.getEnderChestInventory().save(tag);
            tag.putFloat("XP", player.experienceProgress);
            tag.putInt("XPLevel", player.experienceLevel);
            tag.putInt("TotalXP", player.totalExperience);
            tag.putFloat("Health", player.getHealth());
            tag.putInt("Food", player.getFoodData().getFoodLevel());
            tag.putFloat("Saturation", player.getFoodData().getSaturationLevel());

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            NbtIo.writeCompressed(tag, baos);
            byte[] data = baos.toByteArray();

            PreparedStatement ps = conn.prepareStatement(
                    "INSERT OR REPLACE INTO player_data (key, data, last_updated) VALUES (?, ?, CURRENT_TIMESTAMP)"
            );
            ps.setString(1, key);
            ps.setBytes(2, data);
            ps.executeUpdate();
        } catch (Exception e) {
            System.err.println("[AccountSync] 保存玩家数据失败: " + key);
            e.printStackTrace();
        }
    }

    /** 加载玩家数据（key 为账号名） */
    public static void loadPlayerData(ServerPlayer player, String key) {
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT data FROM player_data WHERE key = ?");
            ps.setString(1, key);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                byte[] data = rs.getBytes("data");
                CompoundTag tag = NbtIo.readCompressed(new ByteArrayInputStream(data));

                player.getInventory().clearContent();
                player.getInventory().load(tag);
                player.getEnderChestInventory().load(tag);
                player.experienceProgress = tag.getFloat("XP");
                player.experienceLevel = tag.getInt("XPLevel");
                player.totalExperience = tag.getInt("TotalXP");
                player.setHealth(tag.getFloat("Health"));
                player.getFoodData().setFoodLevel(tag.getInt("Food"));
                player.getFoodData().setSaturation(tag.getFloat("Saturation"));

                player.inventoryMenu.broadcastChanges();
                if (player.containerMenu != player.inventoryMenu) {
                    player.containerMenu.broadcastChanges();
                }
                System.out.println("[AccountSync] 已加载数据: " + key);
            } else {
                System.out.println("[AccountSync] 未找到数据: " + key + "（新账号）");
            }
        } catch (Exception e) {
            System.err.println("[AccountSync] 加载玩家数据失败: " + key);
            e.printStackTrace();
        }
    }

    public static void close() {
        try {
            if (conn != null) conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
