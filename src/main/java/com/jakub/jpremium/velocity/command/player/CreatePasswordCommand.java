package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;

public class CreatePasswordCommand extends PlayerCommand {
   public CreatePasswordCommand(JPremiumVelocity plugin2) {
      super(plugin2, "createPassword");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "createPasswordErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "createPasswordErrorUserNotLogged");
      } else if (user2.hasHashedPassword()) {
         this.messageService.sendMessage(user2, "createPasswordErrorUserAlreadyHasPassword");
      } else {
         boolean flag = this.config.getBoolean("confirmPassword");
         if (args.length != (flag ? 2 : 1)) {
            this.messageService.sendMessage(user2, "createPasswordErrorUsage");
         } else {
            String str = this.config.getString("safePasswordPattern");
            PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
            String str2 = PasswordHasher.hash(algorithm, args[0]);
            if (!args[0].equals(args[flag ? 1 : 0])) {
               this.messageService.sendMessage(user2, "createPasswordErrorDifferentPasswords");
            } else if (!args[0].matches(str)) {
               this.messageService.sendMessage(user2, "createPasswordErrorUnsafePassword");
            } else if (args[0].toLowerCase().contains(player.getUsername().toLowerCase())) {
               this.messageService.sendMessage(user2, "createPasswordErrorPasswordContainsNickname");
            } else if (this.plugin.getBlockedPasswords().contains(args[0].toLowerCase())) {
               this.messageService.sendMessage(user2, "createPasswordErrorPasswordTooWeak");
            } else {
               user2.setHashedPassword(str2);
               this.messageService.sendMessage(user2, "createPasswordSuccessPasswordCreated");
               this.userRepository.updateUser(user2);
               this.plugin.fireEventAsync(new UserEvent.CreatePassword(user2, player));
            }
         }
      }
   }
}
