package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.SecurityCache;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.time.Instant;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;

public class LoginCommand extends PlayerCommand {
   public LoginCommand(JPremium plugin2) {
      super(plugin2, "login");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
      if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "loginErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "loginErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "loginErrorUserNotRegistered");
      } else if (user2.isLogged()) {
         this.messageService.sendMessage(user2, "loginErrorUserAlreadyLogged");
      } else if (args.length != (user2.hasVerificationToken() ? 2 : 1)) {
         this.messageService.sendMessage(user2, user2.hasVerificationToken() ? "loginErrorSecurityUsage" : "loginErrorUsage");
      } else {
         String str = args[0];
         String str2 = user2.getHashedPassword();
         int num = this.config.getInt("automaticSessionTime");
         int num2 = this.config.getInt("maximumLoginTriesBeforeDisconnection");
         boolean flag = this.config.getBoolean("rehashPasswordWhenUsingDifferentAlgorithm");
         PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
         String str3 = player.getAddress().getAddress().getHostAddress();
         if (num2 > 0) {
            int num3 = SecurityCache.getFailedLoginAttempts(str3);
            if (num3 >= num2) {
               this.messageService.disconnect(user2, "loginErrorAddressBanned");
               return;
            }
         }

         if (!PasswordHasher.verify(str, str2)) {
            this.plugin.callEventAsync(new UserEvent.FailedLogin(user2, player, UserEvent.FailedLogin.Reason.WRONG_PASSWORD));
            this.messageService.sendMessage(user2, "loginErrorWrongPassword");
            if (num2 > 0) {
               SecurityCache.incrementFailedLoginAttempts(str3);
            }
         } else {
            if (user2.hasVerificationToken()) {
               int num4;
               try {
                  num4 = Integer.parseInt(args[1]);
               } catch (NumberFormatException ex) {
                  this.plugin.callEventAsync(new UserEvent.FailedLogin(user2, player, UserEvent.FailedLogin.Reason.WRONG_TOTP));
                  this.messageService.sendMessage(user2, "loginErrorWrongCode");
                  if (num2 > 0) {
                     SecurityCache.incrementFailedLoginAttempts(str3);
                  }

                  return;
               }

               if (!this.plugin.getGoogleAuthenticator().authorize(user2.getVerificationToken(), num4)) {
                  this.plugin.callEventAsync(new UserEvent.FailedLogin(user2, player, UserEvent.FailedLogin.Reason.WRONG_TOTP));
                  this.messageService.sendMessage(user2, "loginErrorWrongCode");
                  if (num2 > 0) {
                     SecurityCache.incrementFailedLoginAttempts(str3);
                  }

                  return;
               }
            }

            Instant instant = Instant.now();
            Instant instant2 = instant.plusSeconds(num * 60);
            Server server = player.getServer();
            user2.setLogged(true);
            user2.setAuthDeadlineMillis(0L);
            user2.setLastAddress(str3);
            user2.setLastSeen(instant);
            if (flag && PasswordHasher.needsRehash(algorithm, str2)) {
               user2.setHashedPassword(PasswordHasher.hash(algorithm, str));
            }

            if (!user2.hasFirstAddress()) {
               user2.setFirstAddress(str3);
            }

            if (!user2.hasFirstSeen()) {
               user2.setFirstSeen(instant);
            }

            if (num > 0) {
               user2.setSessionExpires(instant2);
            }

            this.messageService.clearActionBar(user2);
            this.messageService.clearBossBar(user2);
            this.messageService.sendTitleAndChat(user2, "loginSuccessLogged");
            if (!user2.hasEmailAddress()) {
               this.messageService.sendMessage(user2, "loginReminderEmail");
            }

            if (!user2.hasVerificationToken()) {
               this.messageService.sendMessage(user2, "loginReminderSecondFactor");
            }

            this.serverConnector.sendBackendState(user2, server);
            this.serverConnector.connectToMainServer(user2);
            this.userRepository.updateUser(user2);
            this.plugin.callEventAsync(new UserEvent.Login(user2, player));
            if (user2.hasSession()) {
               this.plugin.callEventAsync(new UserEvent.StartSession(user2, player));
            }
         }
      }
   }
}
