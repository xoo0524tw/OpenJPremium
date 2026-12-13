package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class DeactivateSecondFactorCommand extends PlayerCommand {
   public DeactivateSecondFactorCommand(JPremium plugin2) {
      super(plugin2, "deactivateSecondFactor");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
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
            this.plugin.callEventAsync(new UserEvent.DeactivateSecondFactor(user2, player));
         }
      }
   }
}
