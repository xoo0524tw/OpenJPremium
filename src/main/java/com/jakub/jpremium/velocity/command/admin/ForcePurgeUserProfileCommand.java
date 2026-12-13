package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;

public class ForcePurgeUserProfileCommand extends AdminCommand {
   public ForcePurgeUserProfileCommand(JPremiumVelocity plugin) {
      super(plugin, "forcePurgeUserProfile");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forcePurgeUserProfileErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forcePurgeUserProfileErrorUserNotExist");
      } else {
         this.messageService.disconnect(user2, "forcePurgeUserProfileSuccessKickedMessage");
         this.messageService.sendMessage(sender, "forcePurgeUserProfileSuccessUserProfilePurged");
         this.userRepository.deleteUser(user2);
      }
   }
}
