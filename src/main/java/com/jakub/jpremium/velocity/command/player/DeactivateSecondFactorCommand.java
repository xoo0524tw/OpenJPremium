package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;

public class DeactivateSecondFactorCommand extends PlayerCommand {
   public DeactivateSecondFactorCommand(JPremiumVelocity plugin2) {
      super(plugin2, "deactivateSecondFactor");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "deactivateSecondFactorErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "deactivateSecondFactorErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "deactivateSecondFactorErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "deactivateSecondFactorErrorUserNotLogged");
      } else if (!user2.hasVerificationToken()) {
         this.messageService.sendMessage(user2, "deactivateSecondFactorErrorUserHasNotSecondFactor");
      } else if (args.length != 2) {
         this.messageService.sendMessage(user2, "deactivateSecondFactorErrorUsage");
      } else if (!PasswordHasher.verify(args[0], user2.getHashedPassword())) {
         this.messageService.sendMessage(user2, "deactivateSecondFactorErrorWrongPassword");
      } else {
         int num;
         try {
            num = Integer.parseInt(args[1]);
         } catch (NumberFormatException ex) {
            this.messageService.sendMessage(user2, "deactivateSecondFactorErrorWrongCode");
            return;
         }

         if (!this.plugin.getGoogleAuthenticator().authorize(user2.getVerificationToken(), num)) {
            this.messageService.sendMessage(user2, "deactivateSecondFactorErrorWrongCode");
         } else {
            user2.setVerificationToken(null);
            this.messageService.sendMessage(user2, "deactivateSecondFactorSuccessSecondFactorDeactivated");
            this.userRepository.updateUser(user2);
            this.plugin.fireEventAsync(new UserEvent.DeactivateSecondFactor(user2, player));
         }
      }
   }
}
