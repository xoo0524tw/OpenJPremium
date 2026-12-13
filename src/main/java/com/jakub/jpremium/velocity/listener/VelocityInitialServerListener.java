package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityServerConnector;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChooseInitialServerEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.Objects;

public class VelocityInitialServerListener {
   private final UserManager a;
   private final VelocityServerConnector b;

   public VelocityInitialServerListener(JPremiumVelocity plugin) {
      this.a = plugin.getUserManager();
      this.b = plugin.getServerConnector();
   }

   @Subscribe
   public void a(PlayerChooseInitialServerEvent event2) {
      Player player2 = event2.getPlayer();
      UserProfile user2 = this.a.getByUniqueId(player2.getUniqueId()).orElse(null);
      if (!Objects.isNull(user2)) {
         RegisteredServer server2 = this.b.resolveInitialServer(user2);
         if (Objects.nonNull(server2)) {
            event2.setInitialServer(server2);
         }
      }
   }
}
