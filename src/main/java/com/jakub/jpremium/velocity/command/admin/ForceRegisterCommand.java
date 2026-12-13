package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import java.time.Instant;

public class ForceRegisterCommand extends AdminCommand {
   public ForceRegisterCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forceRegister");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 2) {
         this.messageService.sendMessage(sender, "forceRegisterErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceRegisterErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceRegisterErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceRegisterErrorUserPremium");
      } else if (user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceRegisterErrorUserAlreadyRegistered");
      } else {
         int num = this.config.getInt("automaticSessionTime");
         PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
         String str = PasswordHasher.hash(algorithm, args[1]);
         user2.setHashedPassword(str);
         Player player = this.plugin.getPlayer(user2);
         if (player != null) {
            Instant instant = Instant.now();
            Instant instant2 = instant.plusSeconds(num * 60L);
            String str2 = player.getRemoteAddress().getAddress().getHostAddress();
            user2.setLogged(true);
            user2.setAuthDeadlineMillis(0L);
            user2.setLastAddress(str2);
            user2.setLastSeen(instant);
            user2.setFirstAddress(str2);
            user2.setFirstSeen(instant);
            if (num > 0) {
               user2.setSessionExpires(instant2);
            }

            this.messageService.clearActionBar(user2);
            this.messageService.clearBossBar(user2);
            this.messageService.sendTitleAndChat(user2, "registerSuccessRegistered");
            this.serverConnector.sendBackendState(user2, player);
            this.serverConnector.connectToMainServer(user2);
            if (user2.hasSession()) {
               this.plugin.fireEventAsync(new UserEvent.StartSession(user2, player));
            }
         }

         this.messageService.sendMessage(sender, "forceRegisterSuccessRegistered");
         this.userRepository.updateUser(user2);
         this.plugin.fireEventAsync(new UserEvent.Register(user2, sender));
      }
   }
}
