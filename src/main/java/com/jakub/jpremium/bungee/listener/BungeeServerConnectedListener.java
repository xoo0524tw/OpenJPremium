package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeServerConnector;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import java.util.Objects;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.ServerConnectedEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeServerConnectedListener implements Listener {
   private final JPremium a;
   private final BungeeServerConnector b;

   public BungeeServerConnectedListener(JPremium plugin2) {
      this.a = plugin2;
      this.b = plugin2.getServerConnector();
   }

   @EventHandler
   public void a(ServerConnectedEvent event2) {
      ProxiedPlayer player = event2.getPlayer();
      Server server = event2.getServer();
      UserProfile user2 = this.a.getUserManager().getByUniqueId(player.getUniqueId()).orElse(null);
      if (!Objects.isNull(user2)) {
         this.b.sendBackendState(user2, server);
      }
   }
}
