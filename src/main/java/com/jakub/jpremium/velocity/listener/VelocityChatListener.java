package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent.ChatResult;
import com.velocitypowered.api.proxy.Player;
import java.util.Objects;

public class VelocityChatListener {
   private final UserManager a;

   public VelocityChatListener(JPremiumVelocity plugin) {
      this.a = plugin.getUserManager();
   }

   @Subscribe(order = PostOrder.LATE)
   public void a(PlayerChatEvent event2) {
      if (event2.getResult().isAllowed()) {
         this.b(event2);
      }
   }

   private void b(PlayerChatEvent event2) {
      Player player2 = event2.getPlayer();
      UserProfile user2 = this.a.getByUniqueId(player2.getUniqueId()).orElse(null);
      if (Objects.isNull(user2) || !user2.isLogged()) {
         event2.setResult(ChatResult.denied());
      }
   }
}
