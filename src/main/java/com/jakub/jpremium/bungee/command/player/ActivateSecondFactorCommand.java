package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class ActivateSecondFactorCommand extends PlayerCommand {
   public ActivateSecondFactorCommand(JPremium plugin2) {
      super(plugin2, "activateSecondFactor");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
      if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "activateSecondFactorErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "activateSecondFactorErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "activateSecondFactorErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "activateSecondFactorErrorUserNotLogged");
      } else if (user2.hasVerificationToken()) {
         this.messageService.sendMessage(user2, "activateSecondFactorErrorUserHasAlreadySecondFactor");
      } else if (!user2.hasPendingVerificationToken()) {
         this.messageService.sendMessage(user2, "activateSecondFactorErrorUserNotRequestedSecondFactor");
      } else if (args.length != 2) {
         this.messageService.sendMessage(user2, "activateSecondFactorErrorUsage");
      } else if (!PasswordHasher.verify(args[0], user2.getHashedPassword())) {
         this.messageService.sendMessage(user2, "activateSecondFactorErrorWrongPassword");
      } else {
         int num;
         try {
            num = Integer.parseInt(args[1]);
         } catch (NumberFormatException ex) {
            this.messageService.sendMessage(user2, "activateSecondFactorErrorWrongCode");
            return;
         }

         if (!this.plugin.getGoogleAuthenticator().authorize(user2.getPendingVerificationToken(), num)) {
            this.messageService.sendMessage(user2, "activateSecondFactorErrorWrongCode");
         } else {
            user2.setVerificationToken(user2.getPendingVerificationToken());
            user2.setPendingVerificationToken(null);
            this.messageService.sendMessage(user2, "activateSecondFactorSuccessSecondFactorActivated");
            this.userRepository.updateUser(user2);
            this.plugin.callEventAsync(new UserEvent.ActivateSecondFactor(user2, player));
         }
      }
   }
}
