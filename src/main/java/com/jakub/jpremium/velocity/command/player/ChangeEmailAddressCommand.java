package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;

public class ChangeEmailAddressCommand extends PlayerCommand {
   public ChangeEmailAddressCommand(JPremiumVelocity plugin2) {
      super(plugin2, "changeEmailAddress");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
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
         this.plugin.fireEventAsync(new UserEvent.ChangeEmailAddress(user2, player));
      }
   }
}
