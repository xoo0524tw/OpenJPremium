package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;

public class ChangePasswordCommand extends PlayerCommand {
   public ChangePasswordCommand(JPremiumVelocity plugin2) {
      super(plugin2, "changePassword");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "changePasswordErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "changePasswordErrorUserNotLogged");
      } else if (!user2.hasHashedPassword()) {
         this.messageService.sendMessage(user2, "changePasswordErrorUserHasNotPassword");
      } else {
         boolean flag = this.config.getBoolean("confirmPassword");
         if (args.length != (flag ? 3 : 2)) {
            this.messageService.sendMessage(user2, "changePasswordErrorUsage");
         } else if (!args[1].equals(args[flag ? 2 : 1])) {
            this.messageService.sendMessage(user2, "changePasswordErrorDifferentNewPasswords");
         } else {
            String str = this.config.getString("safePasswordPattern");
            PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
            String str2 = PasswordHasher.hash(algorithm, args[1]);
            if (!args[1].matches(str)) {
               this.messageService.sendMessage(user2, "changePasswordErrorUnsafeNewPassword");
            } else if (args[1].toLowerCase().contains(player.getUsername().toLowerCase())) {
               this.messageService.sendMessage(user2, "changePasswordErrorNewPasswordContainsNickname");
            } else if (this.plugin.getBlockedPasswords().contains(args[1].toLowerCase())) {
               this.messageService.sendMessage(user2, "changePasswordErrorPasswordTooWeak");
            } else if (!PasswordHasher.verify(args[0], user2.getHashedPassword())) {
               this.messageService.sendMessage(user2, "changePasswordErrorWrongCurrentPassword");
            } else {
               user2.setHashedPassword(str2);
               this.messageService.sendMessage(user2, "changePasswordSuccessPasswordChanged");
               this.userRepository.updateUser(user2);
               this.plugin.fireEventAsync(new UserEvent.ChangePassword(user2, player));
            }
         }
      }
   }
}
