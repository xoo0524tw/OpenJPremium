package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.time.Instant;
import net.md_5.bungee.api.CommandSender;

public class ForceStartSessionCommand extends AdminCommand {
   public ForceStartSessionCommand(JPremium plugin2) {
      super(plugin2, "forceStartSession");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceStartSessionErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceStartSessionErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceStartSessionErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceStartSessionErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceStartSessionErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(sender, "forceStartSessionErrorUserNotLogged");
      } else if (user2.hasSession()) {
         this.messageService.sendMessage(sender, "forceStartSessionErrorUserAlreadyHasSession");
      } else {
         user2.setSessionExpires(Instant.now().plusSeconds(this.config.getInt("manuallySessionTime") * 60));
         this.messageService.sendMessage(sender, "forceStartSessionSuccessSessionStarted");
         this.messageService.sendMessage(user2, "startSessionSuccessSessionStarted");
         this.userRepository.updateUser(user2);
         this.plugin.callEventAsync(new UserEvent.StartSession(user2, sender));
      }
   }
}
