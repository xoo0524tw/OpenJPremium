package com.jakub.jpremium.backend.listener;

import com.jakub.jpremium.backend.BackendConfig;
import com.jakub.jpremium.backend.BackendUserManager;

import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerLoginEvent.Result;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffectType;

public class BackendPlayerListener implements Listener {
   private final BackendUserManager a;
   private final BackendConfig b;
   private final ItemStack c;

   public BackendPlayerListener(BackendUserManager userManager, BackendConfig config, ItemStack item) {
      this.a = userManager;
      this.b = config;
      this.c = item;
   }

   @EventHandler(priority = EventPriority.LOWEST)
   public void a(PlayerLoginEvent event2) {
      this.a.addSession(BackendUserManager.Session.of(event2.getPlayer()));
   }

   @EventHandler(priority = EventPriority.MONITOR)
   public void b(PlayerLoginEvent event2) {
      if (!event2.getResult().equals(Result.ALLOWED)) {
         this.a.getSession(event2.getPlayer().getUniqueId()).ifPresent(this.a::removeSession);
      }
   }

   @EventHandler
   public void a(PlayerJoinEvent event2) {
      String[] args = this.b.getSpawnLocation().split("/");
      if (Objects.equals(args.length, 6)) {
         event2.getPlayer()
            .teleport(
               new Location(
                  Bukkit.getWorld(args[0]),
                  Double.parseDouble(args[1]),
                  Double.parseDouble(args[2]),
                  Double.parseDouble(args[3]),
                  Float.parseFloat(args[4]),
                  Float.parseFloat(args[5])
               )
            );
      }
   }

   @EventHandler
   public void a(PlayerQuitEvent event2) {
      Player player2 = event2.getPlayer();
      this.a(player2);
      this.b(player2);
      this.c(player2);
      this.a.getSession(player2.getUniqueId()).ifPresent(this.a::removeSession);
   }

   private void a(Player player2) {
      if (this.b.isRestrictedMovement()) {
         player2.setWalkSpeed(0.2F);
         player2.setFlySpeed(0.1F);
      }
   }

   private void b(Player player2) {
      if (this.b.isBlindnessEffect()) {
         player2.removePotionEffect(PotionEffectType.BLINDNESS);
      }
   }

   private void c(Player player2) {
      int num = this.b.getCaptchaMapSlot();
      if (num >= 0) {
         PlayerInventory inventory2 = player2.getInventory();
         ItemStack item = inventory2.getItem(num);
         if (item != null && item.equals(this.c)) {
            inventory2.setItem(num, new ItemStack(Material.AIR));
         }
      }
   }
}
