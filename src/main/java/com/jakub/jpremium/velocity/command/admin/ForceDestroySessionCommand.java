package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;
import java.time.Instant;

public class ForceDestroySessionCommand extends AdminCommand {
   public ForceDestroySessionCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forceDestroySession");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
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
         this.plugin.fireEventAsync(new UserEvent.DestroySession(user2, sender));
      }
   }
}
