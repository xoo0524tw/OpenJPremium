package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.event.player.ServerPreConnectEvent.ServerResult;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.List;
import java.util.Objects;

public class VelocityServerPreConnectListener {
   private final VelocityConfig a;
   private final UserManager b;

   public VelocityServerPreConnectListener(JPremiumVelocity plugin) {
      this.a = plugin.getConfig();
      this.b = plugin.getUserManager();
   }

   @Subscribe
   public void a(ServerPreConnectEvent event2) {
      Player player2 = event2.getPlayer();
      UserProfile user2 = this.b.getByUniqueId(player2.getUniqueId()).orElse(null);
      if (!Objects.isNull(user2)) {
         List list = this.a.getStringList("limboServerNames");
         if (!user2.isLogged()) {
            RegisteredServer server2 = (RegisteredServer)event2.getResult().getServer().orElse(null);
            if (server2 != null && !list.isEmpty() && !list.contains(server2.getServerInfo().getName())) {
               event2.setResult(ServerResult.denied());
            }
         }
      }
   }
}
