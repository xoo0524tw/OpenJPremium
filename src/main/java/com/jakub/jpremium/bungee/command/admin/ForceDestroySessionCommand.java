package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.time.Instant;
import net.md_5.bungee.api.CommandSender;

public class ForceDestroySessionCommand extends AdminCommand {
   public ForceDestroySessionCommand(JPremium plugin2) {
      super(plugin2, "forceDestroySession");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceDestroySessionErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceDestroySessionErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceDestroySessionErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceDestroySessionErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceDestroySessionErrorUserNotRegistered");
      } else if (!user2.hasSession()) {
         this.messageService.sendMessage(sender, "forceDestroySessionErrorUserHasNotSession");
      } else {
         user2.setSessionExpires((Instant)null);
         this.messageService.sendMessage(sender, "forceDestroySessionSuccessSessionDestroyed");
         this.messageService.sendMessage(user2, "destroySessionSuccessSessionDestroyed");
         this.userRepository.updateUser(user2);
         this.plugin.callEventAsync(new UserEvent.DestroySession(user2, sender));
      }
   }
}
