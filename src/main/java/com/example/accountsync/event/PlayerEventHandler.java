package com.example.accountsync.event;

import com.example.accountsync.auth.AuthManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.ItemTossEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class PlayerEventHandler {

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AuthManager.onPlayerJoin(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            AuthManager.onPlayerLeave(player);
        }
    }

    /** 玩家死亡也保存一次，防止死亡丢失 */
    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!event.isWasDeath()) {
                return;
            }
        }
    }

    /** 冻结移动 */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (event.player instanceof ServerPlayer player) {
            if (!AuthManager.isAuthenticated(player.getUUID())) {
                player.setDeltaMovement(0, player.getDeltaMovement().y, 0);
                player.setSprinting(false);
                player.setJumping(false);
            }
        }
    }

    /** 取消所有方块/物品交互 */
    @SubscribeEvent
    public static void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!AuthManager.isAuthenticated(player.getUUID())) {
                event.setCanceled(true);
                player.sendSystemMessage(Component.literal("§c请先登录！"));
            }
        }
    }

    /** 取消攻击实体 */
    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!AuthManager.isAuthenticated(player.getUUID())) {
                event.setCanceled(true);
            }
        }
    }

    /** 取消受伤（未登录时无敌，避免被杀死） */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (!AuthManager.isAuthenticated(player.getUUID())) {
                event.setCanceled(true);
            }
        }
    }

    /** 取消丢弃物品 */
    @SubscribeEvent
    public static void onItemToss(ItemTossEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            if (!AuthManager.isAuthenticated(player.getUUID())) {
                event.setCanceled(true);
            }
        }
    }

    /** 取消聊天 */
    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        ServerPlayer player = event.getPlayer();
        if (!AuthManager.isAuthenticated(player.getUUID())) {
            event.setCanceled(true);
            player.sendSystemMessage(Component.literal("§c请先登录！"));
        }
    }
}
