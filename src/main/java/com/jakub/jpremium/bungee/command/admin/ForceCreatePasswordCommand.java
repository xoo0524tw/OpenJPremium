package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import net.md_5.bungee.api.CommandSender;

public class ForceCreatePasswordCommand extends AdminCommand {
   public ForceCreatePasswordCommand(JPremium plugin2) {
      super(plugin2, "forceCreatePassword");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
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
         this.plugin.callEventAsync(new UserEvent.CreatePassword(user2, sender));
      }
   }
}
