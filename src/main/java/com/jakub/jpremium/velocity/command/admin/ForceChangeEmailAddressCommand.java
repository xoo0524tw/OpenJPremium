package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;

public class ForceChangeEmailAddressCommand extends AdminCommand {
   public ForceChangeEmailAddressCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forceChangeEmailAddress");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 2) {
         this.messageService.sendMessage(sender, "forceChangeEmailAddressErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceChangeEmailAddressErrorUserNotExist");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceChangeEmailAddressErrorUserNotRegistered");
      } else if (!user2.hasHashedPassword()) {
         this.messageService.sendMessage(sender, "forceChangeEmailAddressErrorUserHasNotPassword");
      } else {
         String str = args[1].toLowerCase();
         if (!CommonUtil.EMAIL_PATTERN.matcher(str).matches()) {
            this.messageService.sendMessage(sender, "forceChangeEmailAddressErrorWrongEmailAddress");
         } else {
            user2.setEmailAddress(str);
            this.messageService.sendMessage(sender, "forceChangeEmailAddressSuccessEmailAddressChanged");
            this.messageService.sendMessage(user2, "changeEmailAddressSuccessEmailAddressChanged");
            this.userRepository.updateUser(user2);
            this.plugin.fireEventAsync(new UserEvent.ChangeEmailAddress(user2, sender));
         }
      }
   }
}
