package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.jakub.jpremium.velocity.VelocityMessageService;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.proxy.Player;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class VelocityPostLoginListener {
   private final JPremiumVelocity a;
   private final VelocityConfig b;
   private final UserRepository c;
   private final VelocityMessageService d;

   public VelocityPostLoginListener(JPremiumVelocity plugin) {
      this.a = plugin;
      this.b = plugin.getConfig();
      this.c = plugin.getUserRepository();
      this.d = plugin.getMessageService();
   }

   @Subscribe
   public void a(PostLoginEvent event2) {
      Player player = event2.getPlayer();
      UserProfile user2 = this.a.getUserManager().getByUniqueId(player.getUniqueId()).orElse(null);
      if (!Objects.isNull(user2)) {
         Instant instant = Instant.now();
         Instant instant2 = user2.getSessionExpires();
         String str = user2.getLastAddress();
         String str2 = player.getRemoteAddress().getAddress().getHostAddress();
         user2.setLogged(user2.isPremium() || user2.isBedrock());
         if (user2.hasSession()) {
            if (instant.isBefore(instant2) && str2.equals(str)) {
               user2.setLogged(true);
            } else {
               user2.setSessionExpires((Instant)null);
               this.a.runAsync(() -> this.c.updateUser(user2));
            }
         }

         if (user2.isLogged()) {
            String str3 = user2.isBedrock() ? "joinSessionBedrock" : (user2.isPremium() ? "joinSessionPremium" : "joinSessionCracked");
            user2.setLastAddress(str2);
            user2.setLastSeen(instant);
            if (!user2.hasFirstAddress()) {
               user2.setFirstAddress(str2);
            }

            if (!user2.hasFirstSeen()) {
               user2.setFirstSeen(instant);
            }

            int num = this.b.getInt("delayTitlesAfterJoinTime");
            this.a.runAsync(() -> this.c.updateUser(user2));
            this.a.fireEventAsync(new UserEvent.Login(user2, null));
            if (num > 0) {
               this.a.scheduleDelayed(() -> {
                  this.d.sendTitleAndChat(user2, str3);
                  if (!user2.isPremium() && !user2.isBedrock()) {
                     if (!user2.hasEmailAddress()) {
                        this.d.sendMessage(user2, "loginReminderEmail");
                     }

                     if (!user2.hasVerificationToken()) {
                        this.d.sendMessage(user2, "loginReminderSecondFactor");
                     }
                  }
               }, num, TimeUnit.MILLISECONDS);
            } else {
               this.d.sendTitleAndChat(user2, str3);
               if (!user2.isPremium() && !user2.isBedrock()) {
                  if (!user2.hasEmailAddress()) {
                     this.d.sendMessage(user2, "loginReminderEmail");
                  }

                  if (!user2.hasVerificationToken()) {
                     this.d.sendMessage(user2, "loginReminderSecondFactor");
                  }
               }
            }
         } else {
            int num2 = this.b.getInt("maximumAuthorisationTime");
            int num3 = this.b.getInt("delayTitlesAfterJoinTime");
            long value = System.currentTimeMillis() + num2 * 1000L;
            String str4 = CommonUtil.generateCaptchaCode();
            String str5 = user2.isRegistered() ? (user2.hasVerificationToken() ? "joinRequireSecurityLogin" : "joinRequireLogin") : "joinRequireRegister";
            String[] args = user2.isRegistered() ? new String[0] : new String[]{"%captcha_code%", str4};
            user2.setCaptchaCode(str4);
            user2.setAuthDeadlineMillis(value);
            if (num3 > 0) {
               this.a.scheduleDelayed(() -> this.d.sendTitleAndChat(user2, str5, args), num3, TimeUnit.MILLISECONDS);
            } else {
               this.d.sendTitleAndChat(user2, str5, args);
            }
         }
      }
   }
}
