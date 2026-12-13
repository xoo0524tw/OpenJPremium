package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.time.Instant;
import java.util.Objects;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;

public class ForceLoginCommand extends AdminCommand {
   public ForceLoginCommand(JPremium plugin2) {
      super(plugin2, "forceLogin");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceLoginErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceLoginErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceLoginErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceLoginErrorUserPremium");
      } else {
         ProxiedPlayer player = this.plugin.getPlayer(user2);
         if (Objects.isNull(player)) {
            this.messageService.sendMessage(sender, "forceLoginErrorUserNotOnline");
         } else if (!user2.isRegistered()) {
            this.messageService.sendMessage(sender, "forceLoginErrorUserNotRegistered");
         } else if (user2.isLogged()) {
            this.messageService.sendMessage(sender, "forceLoginErrorUserAlreadyLogged");
         } else {
            int num = this.config.getInt("automaticSessionTime");
            Instant instant = Instant.now();
            Instant instant2 = instant.plusSeconds(num * 60);
            Server server = player.getServer();
            String str = player.getAddress().getAddress().getHostAddress();
            user2.setLogged(true);
            user2.setAuthDeadlineMillis(0L);
            user2.setLastAddress(str);
            user2.setLastSeen(instant);
            if (!user2.hasFirstAddress()) {
               user2.setFirstAddress(str);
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
            this.messageService.sendMessage(sender, "forceLoginSuccessLogged");
            if (!user2.hasEmailAddress()) {
               this.messageService.sendMessage(user2, "loginReminderEmail");
            }

            if (!user2.hasVerificationToken()) {
               this.messageService.sendMessage(user2, "loginReminderSecondFactor");
            }

            this.serverConnector.sendBackendState(user2, server);
            this.serverConnector.connectToMainServer(user2);
            this.userRepository.updateUser(user2);
            this.plugin.callEventAsync(new UserEvent.Login(user2, sender));
            if (user2.hasSession()) {
               this.plugin.callEventAsync(new UserEvent.StartSession(user2, player));
            }
         }
      }
   }
}
