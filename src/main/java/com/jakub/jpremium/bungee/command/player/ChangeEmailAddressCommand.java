package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class ChangeEmailAddressCommand extends PlayerCommand {
   public ChangeEmailAddressCommand(JPremium plugin2) {
      super(plugin2, "changeEmailAddress");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
      if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "changeEmailAddressErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "changeEmailAddressErrorUserNotLogged");
      } else if (!user2.hasHashedPassword()) {
         this.messageService.sendMessage(user2, "changeEmailAddressErrorUserHasNotPassword");
      } else if (args.length != 2) {
         this.messageService.sendMessage(user2, "changeEmailAddressErrorUsage");
      } else if (!PasswordHasher.verify(args[0], user2.getHashedPassword())) {
         this.messageService.sendMessage(user2, "changeEmailAddressErrorWrongPassword");
      } else if (!CommonUtil.EMAIL_PATTERN.matcher(args[1]).matches()) {
         this.messageService.sendMessage(user2, "changeEmailAddressErrorWrongEmailAddress");
      } else {
         user2.setEmailAddress(args[1]);
         this.messageService.sendMessage(user2, "changeEmailAddressSuccessEmailAddressChanged");
         this.userRepository.updateUser(user2);
         this.plugin.callEventAsync(new UserEvent.ChangeEmailAddress(user2, player));
      }
   }
}
