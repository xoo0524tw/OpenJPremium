package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;

public class ForceChangePasswordCommand extends AdminCommand {
   public ForceChangePasswordCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forceChangePassword");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 2) {
         this.messageService.sendMessage(sender, "forceChangePasswordErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceChangePasswordErrorUserNotExist");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceChangePasswordErrorUserNotRegistered");
      } else if (!user2.hasHashedPassword()) {
         this.messageService.sendMessage(sender, "forceChangePasswordErrorUserHasNotPassword");
      } else {
         PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
         String str = PasswordHasher.hash(algorithm, args[1]);
         user2.setHashedPassword(str);
         this.messageService.sendMessage(sender, "forceChangePasswordSuccessPasswordChanged");
         this.messageService.sendMessage(user2, "changePasswordSuccessPasswordChanged");
         this.userRepository.updateUser(user2);
         this.plugin.fireEventAsync(new UserEvent.ChangePassword(user2, sender));
      }
   }
}
