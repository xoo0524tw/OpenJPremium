package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import java.util.List;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.TabCompleteEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeTabCompleteListener implements Listener {
   private final BungeeConfig a;
   private final UserManager b;

   public BungeeTabCompleteListener(JPremium plugin2) {
      this.a = plugin2.getConfig();
      this.b = plugin2.getUserManager();
   }

   @EventHandler(priority = -64)
   public void a(TabCompleteEvent event2) {
      if (!event2.isCancelled()) {
         this.c(event2);
      }
   }

   @EventHandler(priority = 64)
   public void b(TabCompleteEvent event2) {
      if (!event2.isCancelled()) {
         this.c(event2);
      }
   }

   private void c(TabCompleteEvent event2) {
      ProxiedPlayer player = (ProxiedPlayer)event2.getSender();
      UserProfile user2 = this.b.getByUniqueId(player.getUniqueId()).orElseThrow();
      if (!user2.isLogged()) {
         List list = this.a.getStringList("logoutUserCommands");
         if (!list.contains(this.d(event2))) {
            event2.setCancelled(true);
         }
      }
   }

   private String d(TabCompleteEvent event2) {
      String str = event2.getCursor().split(" ")[0];
      return str.length() > 1 ? str.substring(1) : str;
   }
}
