package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import net.md_5.bungee.api.CommandSender;

public class ForceChangeEmailAddressCommand extends AdminCommand {
   public ForceChangeEmailAddressCommand(JPremium plugin2) {
      super(plugin2, "forceChangeEmailAddress");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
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
            this.plugin.callEventAsync(new UserEvent.ChangeEmailAddress(user2, sender));
         }
      }
   }
}
