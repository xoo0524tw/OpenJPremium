package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;

public class ConfirmPasswordRecoveryCommand extends PlayerCommand {
   public ConfirmPasswordRecoveryCommand(JPremiumVelocity plugin2) {
      super(plugin2, "confirmPasswordRecovery");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "confirmPasswordRecoveryErrorUserNotRegistered");
      } else if (!user2.hasRecoveryCode()) {
         this.messageService.sendMessage(user2, "confirmPasswordRecoveryErrorUserHasNotRecoveryCode");
      } else {
         boolean flag = this.config.getBoolean("confirmPassword");
         if (args.length != (flag ? 3 : 2)) {
            this.messageService.sendMessage(user2, "confirmPasswordRecoveryErrorUsage");
         } else if (!args[1].equals(args[flag ? 2 : 1])) {
            this.messageService.sendMessage(user2, "confirmPasswordRecoveryErrorDifferentNewPasswords");
         } else {
            String str = this.config.getString("safePasswordPattern");
            PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
            String str2 = PasswordHasher.hash(algorithm, args[1]);
            if (!args[1].matches(str)) {
               this.messageService.sendMessage(user2, "confirmPasswordRecoveryErrorUnsafeNewPassword");
            } else if (args[1].toLowerCase().contains(player.getUsername().toLowerCase())) {
               this.messageService.sendMessage(user2, "confirmPasswordRecoveryErrorNewPasswordContainsNickname");
            } else if (this.plugin.getBlockedPasswords().contains(args[1].toLowerCase())) {
               this.messageService.sendMessage(user2, "confirmPasswordRecoveryErrorPasswordTooWeak");
            } else if (!user2.getRecoveryCode().equals(args[0])) {
               this.messageService.sendMessage(user2, "confirmPasswordRecoveryErrorWrongRecoveryCode");
            } else {
               user2.setRecoveryCode(null);
               user2.setHashedPassword(str2);
               this.messageService.sendMessage(user2, "confirmPasswordRecoverySuccessConfirmedPasswordRecovery");
               this.userRepository.updateUser(user2);
               this.plugin.fireEventAsync(new UserEvent.RecoveryPassword(user2, player));
            }
         }
      }
   }
}
