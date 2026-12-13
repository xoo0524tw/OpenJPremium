package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.KickedFromServerEvent;
import com.velocitypowered.api.event.player.KickedFromServerEvent.Notify;
import com.velocitypowered.api.event.player.KickedFromServerEvent.RedirectPlayer;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.util.List;
import java.util.Objects;
import net.kyori.adventure.text.Component;

public class VelocityKickListener {
   private final JPremiumVelocity a;

   public VelocityKickListener(JPremiumVelocity plugin) {
      this.a = plugin;
   }

   @Subscribe
   public void a(KickedFromServerEvent event2) {
      Player player2 = event2.getPlayer();
      UserProfile user2 = this.a.getUserManager().getByUniqueId(player2.getUniqueId()).orElse(null);
      if (Objects.nonNull(user2) && user2.isInitialServerConnected()) {
         user2.setInitialServerConnected(false);
         List list = this.a.getConfig().getStringList("mainServerNames");
         Component component = this.a.getMessageService().formatMessage("lastServerRedirectionError", player2.getUsername());
         if (player2.getCurrentServer().isPresent() && list.contains(((ServerConnection)player2.getCurrentServer().get()).getServerInfo().getName())) {
            event2.setResult(Notify.create(component));
            return;
         }

         RegisteredServer server2 = this.a.getServerConnector().findLeastPopulatedServer(list);
         event2.setResult(RedirectPlayer.create(server2, component));
      }
   }
}
