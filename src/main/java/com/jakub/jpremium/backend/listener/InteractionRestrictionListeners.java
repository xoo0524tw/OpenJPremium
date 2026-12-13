package com.jakub.jpremium.backend.listener;

import com.jakub.jpremium.backend.BackendUserManager;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerPickupItemEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public class InteractionRestrictionListeners {
   private InteractionRestrictionListeners() {
      throw new AssertionError();
   }

   public static class BasicInteractions extends AbstractRestrictionListener {
      public BasicInteractions(BackendUserManager userManager) {
         super(userManager);
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(BlockBreakEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(BlockPlaceEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(EntityDamageEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getEntity());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(EntityDamageByEntityEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getDamager());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(EntityTargetLivingEntityEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getTarget());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(FoodLevelChangeEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getEntity());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(InventoryOpenEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(InventoryClickEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getWhoClicked());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(AsyncPlayerChatEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(PlayerCommandPreprocessEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(PlayerInteractEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(PlayerInteractEntityEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(PlayerItemHeldEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(PlayerDropItemEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(PlayerPickupItemEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }
   }

   public static class OffHandInteractions extends AbstractRestrictionListener {
      public OffHandInteractions(BackendUserManager userManager) {
         super(userManager);
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(PlayerSwapHandItemsEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getPlayer());
      }

      @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
      public void a(EntityToggleGlideEvent userManager) {
         this.cancelIfUnauthenticated(userManager, userManager.getEntity());
      }
   }
}
