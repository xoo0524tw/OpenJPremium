package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;

public class ForceDeactivateSecondFactorCommand extends AdminCommand {
   public ForceDeactivateSecondFactorCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forceDeactivateSecondFactor");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceDeactivateSecondFactorErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceDeactivateSecondFactorErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceDeactivateSecondFactorErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceDeactivateSecondFactorErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceDeactivateSecondFactorErrorUserNotRegistered");
      } else if (!user2.hasVerificationToken()) {
         this.messageService.sendMessage(sender, "forceDeactivateSecondFactorErrorUserHasNotSecondFactor");
      } else {
         user2.setVerificationToken(null);
         this.messageService.sendMessage(sender, "forceDeactivateSecondFactorSuccessSecondFactorDeactivated");
         this.messageService.sendMessage(user2, "deactivateSecondFactorSuccessSecondFactorDeactivated");
         this.userRepository.updateUser(user2);
         this.plugin.fireEventAsync(new UserEvent.DeactivateSecondFactor(user2, sender));
      }
   }
}
