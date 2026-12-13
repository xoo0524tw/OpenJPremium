package com.jakub.jpremium.backend.listener;

import com.jakub.jpremium.backend.BackendUserManager;

import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;

public class MovementRestrictionListener extends AbstractRestrictionListener {
   public MovementRestrictionListener(BackendUserManager userManager) {
      super(userManager);
   }

   @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
   public void a(PlayerMoveEvent event2) {
      Location location = event2.getFrom();
      Location location2 = event2.getTo();
      if ((location.getX() != location2.getX() || location.getY() != location2.getY() || location.getZ() != location2.getZ()) && this.isUnauthenticatedPlayer(event2.getPlayer())) {
         location.setYaw(location2.getYaw());
         location.setPitch(location2.getPitch());
         event2.setTo(location);
      }
   }
}
