package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;
import java.time.Instant;

public class UnregisterCommand extends PlayerCommand {
   public UnregisterCommand(JPremiumVelocity plugin2) {
      super(plugin2, "unregister");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "unregisterErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "unregisterErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "unregisterErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "unregisterErrorUserNotLogged");
      } else if (args.length != 1) {
         this.messageService.sendMessage(user2, "unregisterErrorUsage");
      } else if (!PasswordHasher.verify(args[0], user2.getHashedPassword())) {
         this.messageService.sendMessage(user2, "unregisterErrorWrongPassword");
      } else if (user2.hasVerificationToken()) {
         this.messageService.sendMessage(user2, "unregisterErrorSecondFactorActivated");
      } else {
         this.executeWithConfirmation(user2, "unregisterConfirmation", () -> {
            user2.setLogged(false);
            user2.setHashedPassword((String)null);
            user2.setVerificationToken(null);
            user2.setEmailAddress((String)null);
            user2.setSessionExpires((Instant)null);
            user2.setLastAddress(null);
            user2.setLastSeen((Instant)null);
            user2.setFirstAddress(null);
            user2.setFirstSeen((Instant)null);
            user2.setPendingVerificationToken(null);
            user2.setCaptchaCode(null);
            this.messageService.disconnect(user2, "unregisterSuccessUnregistered");
            this.userRepository.updateUser(user2);
            this.plugin.fireEventAsync(new UserEvent.Unregister(user2, player));
         });
      }
   }
}
