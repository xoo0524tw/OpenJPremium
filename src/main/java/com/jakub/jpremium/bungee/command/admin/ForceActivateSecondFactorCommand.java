package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import net.md_5.bungee.api.CommandSender;

public class ForceActivateSecondFactorCommand extends AdminCommand {
   public ForceActivateSecondFactorCommand(JPremium plugin2) {
      super(plugin2, "forceActivateSecondFactor");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceActivateSecondFactorErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceActivateSecondFactorErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceActivateSecondFactorErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceActivateSecondFactorErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceActivateSecondFactorErrorUserNotRegistered");
      } else if (user2.hasVerificationToken()) {
         this.messageService.sendMessage(sender, "forceActivateSecondFactorErrorUserHasAlreadySecondFactor");
      } else if (!user2.hasPendingVerificationToken()) {
         this.messageService.sendMessage(sender, "forceActivateSecondFactorErrorUserNotRequestedSecondFactor");
      } else {
         user2.setVerificationToken(user2.getPendingVerificationToken());
         user2.setPendingVerificationToken(null);
         this.messageService.sendMessage(sender, "forceActivateSecondFactorSuccessSecondFactorActivated");
         this.messageService.sendMessage(user2, "activateSecondFactorSuccessSecondFactorActivated");
         this.userRepository.updateUser(user2);
         this.plugin.callEventAsync(new UserEvent.ActivateSecondFactor(user2, sender));
      }
   }
}
