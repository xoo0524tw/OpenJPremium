package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityMessageService;
import com.jakub.jpremium.velocity.VelocityServerConnector;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import java.util.Objects;

public class VelocityServerPostConnectListener {
   private final UserManager a;
   private final VelocityServerConnector b;
   private final VelocityMessageService c;

   public VelocityServerPostConnectListener(JPremiumVelocity plugin) {
      this.a = plugin.getUserManager();
      this.b = plugin.getServerConnector();
      this.c = plugin.getMessageService();
   }

   @Subscribe
   public void a(ServerPostConnectEvent event2) {
      Player player2 = event2.getPlayer();
      UserProfile user2 = this.a.getByUniqueId(player2.getUniqueId()).orElse(null);
      if (!Objects.isNull(user2)) {
         if (user2.isInitialServerConnected()) {
            user2.setInitialServerConnected(false);
            this.c.sendMessage(user2, "lastServerRedirection");
         }

         this.b.sendBackendState(user2, player2);
      }
   }
}
