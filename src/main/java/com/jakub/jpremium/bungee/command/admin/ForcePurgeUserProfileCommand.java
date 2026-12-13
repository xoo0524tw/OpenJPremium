package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import net.md_5.bungee.api.CommandSender;

public class ForcePurgeUserProfileCommand extends AdminCommand {
   public ForcePurgeUserProfileCommand(JPremium plugin) {
      super(plugin, "forcePurgeUserProfile");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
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
