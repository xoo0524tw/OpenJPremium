package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;

public class ForceCreatePasswordCommand extends AdminCommand {
   public ForceCreatePasswordCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forceCreatePassword");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 2) {
         this.messageService.sendMessage(sender, "forceCreatePasswordErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceCreatePasswordErrorUserNotExist");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceCreatePasswordErrorUserNotRegistered");
      } else if (user2.hasHashedPassword()) {
         this.messageService.sendMessage(sender, "forceCreatePasswordErrorUserAlreadyHasPassword");
      } else {
         PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
         String str = PasswordHasher.hash(algorithm, args[1]);
         user2.setHashedPassword(str);
         this.messageService.sendMessage(sender, "forceCreatePasswordSuccessPasswordCreated");
         this.messageService.sendMessage(user2, "createPasswordSuccessPasswordCreated");
         this.userRepository.updateUser(user2);
         this.plugin.fireEventAsync(new UserEvent.CreatePassword(user2, sender));
      }
   }
}
