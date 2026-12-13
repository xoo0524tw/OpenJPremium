package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import java.util.List;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ChatEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeChatListener implements Listener {
   private final BungeeConfig a;
   private final UserManager b;

   public BungeeChatListener(JPremium plugin2) {
      this.a = plugin2.getConfig();
      this.b = plugin2.getUserManager();
   }

   @EventHandler(priority = -64)
   public void a(ChatEvent event2) {
      if (!event2.isCancelled()) {
         this.c(event2);
      }
   }

   @EventHandler(priority = 64)
   public void b(ChatEvent event2) {
      if (!event2.isCancelled()) {
         this.c(event2);
      }
   }

   private void c(ChatEvent event2) {
      ProxiedPlayer player = (ProxiedPlayer)event2.getSender();
      UserProfile user2 = this.b.getByUniqueId(player.getUniqueId()).orElseThrow();
      if (!user2.isLogged()) {
         if (!event2.isCommand()) {
            event2.setCancelled(true);
         } else {
            List list = this.a.getStringList("logoutUserCommands");
            if (!list.contains(this.d(event2))) {
               event2.setCancelled(true);
            }
         }
      }
   }

   private String d(ChatEvent event2) {
      String str = event2.getMessage().split(" ")[0];
      return str.length() > 1 ? str.substring(1) : str;
   }
}
