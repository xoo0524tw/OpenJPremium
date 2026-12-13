package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import net.md_5.bungee.api.CommandSender;

public class ForceConfirmPasswordRecoveryCommand extends AdminCommand {
   public ForceConfirmPasswordRecoveryCommand(JPremium plugin2) {
      super(plugin2, "forceConfirmPasswordRecovery");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
      if (args.length != 2) {
         this.messageService.sendMessage(sender, "forceConfirmPasswordRecoveryErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceConfirmPasswordRecoveryErrorUserNotExist");
      } else if (!user2.hasRecoveryCode()) {
         this.messageService.sendMessage(sender, "forceConfirmPasswordRecoveryErrorUserHasNotRecoveryCode");
      } else {
         PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
         String str = PasswordHasher.hash(algorithm, args[1]);
         user2.setHashedPassword(str);
         user2.setRecoveryCode(null);
         this.messageService.sendMessage(sender, "forceConfirmPasswordRecoverySuccessConfirmedPasswordRecovery");
         this.messageService.sendMessage(user2, "confirmPasswordRecoverySuccessConfirmedPasswordRecovery");
         this.userRepository.updateUser(user2);
         this.plugin.callEventAsync(new UserEvent.RecoveryPassword(user2, sender));
      }
   }
}
