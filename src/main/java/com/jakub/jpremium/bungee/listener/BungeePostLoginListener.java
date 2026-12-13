package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.BungeeMessageService;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.time.Instant;
import java.util.concurrent.TimeUnit;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PostLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeePostLoginListener implements Listener {
   private final JPremium a;
   private final BungeeConfig b;
   private final UserRepository c;
   private final BungeeMessageService d;

   public BungeePostLoginListener(JPremium plugin2) {
      this.a = plugin2;
      this.b = plugin2.getConfig();
      this.c = plugin2.getUserRepository();
      this.d = plugin2.getMessageService();
   }

   @EventHandler
   public void a(PostLoginEvent event2) {
      ProxiedPlayer player = event2.getPlayer();
      UserProfile user2 = this.a.getUserManager().getByUniqueId(player.getUniqueId()).orElseThrow();
      Instant instant = Instant.now();
      Instant instant2 = user2.getSessionExpires();
      String str = user2.getLastAddress();
      String str2 = player.getAddress().getAddress().getHostAddress();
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
         this.a.callEventAsync(new UserEvent.Login(user2, null));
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

               if (user2.isInitialServerConnected()) {
                  user2.setInitialServerConnected(false);
                  this.d.sendMessage(user2, "lastServerRedirection");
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

            if (user2.isInitialServerConnected()) {
               user2.setInitialServerConnected(false);
               this.d.sendMessage(user2, "lastServerRedirection");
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
