package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;
import java.time.Instant;

public class StartSessionCommand extends PlayerCommand {
   public StartSessionCommand(JPremiumVelocity plugin2) {
      super(plugin2, "startSession");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "startSessionErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "startSessionErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "startSessionErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "startSessionErrorUserNotLogged");
      } else if (user2.hasSession()) {
         this.messageService.sendMessage(user2, "startSessionErrorUserHasAlreadySession");
      } else if (args.length != 0) {
         this.messageService.sendMessage(user2, "startSessionErrorUsage");
      } else {
         user2.setSessionExpires(Instant.now().plusSeconds(this.config.getInt("manuallySessionTime") * 60L));
         this.messageService.sendMessage(user2, "startSessionSuccessSessionStarted");
         this.userRepository.updateUser(user2);
         this.plugin.fireEventAsync(new UserEvent.StartSession(user2, player));
      }
   }
}
