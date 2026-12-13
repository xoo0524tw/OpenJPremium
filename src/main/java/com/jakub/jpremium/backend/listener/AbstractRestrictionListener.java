package com.jakub.jpremium.backend.listener;

import com.jakub.jpremium.backend.BackendUserManager;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Listener;

public abstract class AbstractRestrictionListener implements Listener {
   private final BackendUserManager a;

   public AbstractRestrictionListener(BackendUserManager userManager) {
      this.a = userManager;
   }

   protected boolean isUnauthenticatedPlayer(Entity entity2) {
      return entity2 instanceof Player
         && this.a
            .getSession(entity2.getUniqueId())
            .filter(val -> !val.getPlayer().hasMetadata("NPC"))
            .filter(val -> !val.getAuthState().isAuthenticated())
            .isPresent();
   }

   protected void cancelIfUnauthenticated(Cancellable event2, Entity entity2) {
      if (this.isUnauthenticatedPlayer(entity2)) {
         event2.setCancelled(true);
      }
   }
}
