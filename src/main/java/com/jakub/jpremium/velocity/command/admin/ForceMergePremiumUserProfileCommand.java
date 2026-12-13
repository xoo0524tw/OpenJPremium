package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;

public class ForceMergePremiumUserProfileCommand extends AdminCommand {
   public ForceMergePremiumUserProfileCommand(JPremiumVelocity plugin) {
      super(plugin, "forceMergePremiumUserProfile");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 2) {
         this.messageService.sendMessage(sender, "forceMergePremiumUserProfileErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceMergePremiumUserProfileErrorUserNotExist");
      } else if (!user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceMergePremiumUserProfileErrorUserNotPremium");
      } else {
         UserProfile user3 = this.userRepository.findByNickname(args[1]).orElse(null);
         if (user3 == null) {
            this.messageService.sendMessage(sender, "forceMergePremiumUserProfileErrorMergedWithUserNotExist");
         } else if (user3.isBedrock()) {
            this.messageService.sendMessage(sender, "forceMergePremiumUserProfileErrorMergedWithUserBedrock");
         } else if (user3.isPremium()) {
            this.messageService.sendMessage(sender, "forceMergePremiumUserProfileErrorMergedWithUserPremium");
         } else {
            user3.setPremiumId(user2.getPremiumId());
            user3.setLastNickname(user2.getLastNickname());
            this.messageService.disconnect(user2, "forceMergePremiumUserProfileSuccessKickedMessage");
            this.messageService.disconnect(user3, "forceMergePremiumUserProfileSuccessKickedMessage");
            this.userRepository.deleteUser(user2);
            this.userRepository.updateUser(user3);
            this.messageService.sendMessage(sender, "forceMergePremiumUserProfileSuccessMerged");
         }
      }
   }
}
