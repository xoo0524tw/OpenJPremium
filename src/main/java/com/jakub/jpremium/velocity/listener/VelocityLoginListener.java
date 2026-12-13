package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.jakub.jpremium.velocity.VelocityMessageService;
import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.ResultedEvent.ComponentResult;
import com.velocitypowered.api.event.connection.LoginEvent;
import java.time.Instant;
import java.util.UUID;
import net.kyori.adventure.text.Component;

public class VelocityLoginListener {
   private final JPremiumVelocity a;
   private final VelocityConfig b;
   private final UserRepository c;
   private final VelocityMessageService d;

   public VelocityLoginListener(JPremiumVelocity plugin) {
      this.a = plugin;
      this.b = plugin.getConfig();
      this.c = plugin.getUserRepository();
      this.d = plugin.getMessageService();
   }

   @Subscribe(order = PostOrder.FIRST)
   public EventTask a(LoginEvent event2) {
      String str = event2.getPlayer().getRemoteAddress().getAddress().getHostAddress();
      String str2 = event2.getPlayer().getUsername();
      UUID uniqueId = event2.getPlayer().getUniqueId();
      Component component = this.d.formatMessage("preLoginErrorUserNotLoaded", str2);
      Component component2 = this.d.formatMessage("preLoginErrorUserCannotBeLoaded", str2);
      UserProfile user2 = this.a.getUserManager().getByUniqueId(uniqueId).orElse(null);
      if (user2 == null) {
         boolean flag = this.b.getBoolean("floodgateSupport");
         if (flag && uniqueId.getMostSignificantBits() == 0L) {
            return EventTask.async(() -> {
               UserProfile user3 = this.c.findByUniqueId(uniqueId).orElse(null);
               if (user3 != null) {
                  this.a.getUserManager().addUser(user3);
                  if (!str2.equals(user3.getLastNickname())) {
                     user3.setLastNickname(str2);
                     this.c.updateUser(user3);
                  }
               } else {
                  UserProfile user4 = new UserProfile(uniqueId);
                  user4.setLastNickname(str2);
                  user4.setFirstAddress(str);
                  user4.setFirstSeen(Instant.now());
                  this.c.insertUser(user4);
                  this.a.getUserManager().addUser(user4);
                  this.a.fireEventAsync(new UserEvent.Register(user4, null));
               }
            });
         }

         if (flag && !CommonUtil.compileUsernamePattern(this.b.getString("allowedUsernamePattern")).matcher(str2).matches()) {
            event2.setResult(ComponentResult.denied(this.d.formatMessage("preLoginErrorInvalidNickname", str2)));
            return null;
         }

         event2.setResult(ComponentResult.denied(component));
      }

      return null;
   }
}
