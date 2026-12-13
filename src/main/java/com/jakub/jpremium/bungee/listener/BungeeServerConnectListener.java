package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.BungeeServerConnector;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import java.util.List;
import java.util.Objects;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ServerConnectEvent;
import net.md_5.bungee.api.event.ServerConnectEvent.Reason;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeServerConnectListener implements Listener {
   private final BungeeConfig a;
   private final BungeeServerConnector b;
   private final UserManager c;

   public BungeeServerConnectListener(JPremium plugin2) {
      this.a = plugin2.getConfig();
      this.b = plugin2.getServerConnector();
      this.c = plugin2.getUserManager();
   }

   @EventHandler(priority = 64)
   public void a(ServerConnectEvent event2) {
      ProxiedPlayer player = event2.getPlayer();
      UserProfile user2 = this.c.getByUniqueId(player.getUniqueId()).orElse(null);
      if (!Objects.isNull(user2)) {
         Reason reason = event2.getReason();
         ServerInfo server = event2.getTarget();
         String str = server.getName();
         List list = this.a.getStringList("limboServerNames");
         if (reason.equals(Reason.JOIN_PROXY) || reason.equals(Reason.LOBBY_FALLBACK) || reason.equals(Reason.UNKNOWN)) {
            ServerInfo server2 = this.b.resolveTargetServer(user2, server);
            if (Objects.nonNull(server2)) {
               event2.setTarget(server2);
            }
         } else if (!user2.isLogged() && !list.isEmpty() && !list.contains(str)) {
            event2.setCancelled(true);
         }
      }
   }
}
