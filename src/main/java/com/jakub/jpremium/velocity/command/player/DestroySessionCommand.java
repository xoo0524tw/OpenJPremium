package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;
import java.time.Instant;

public class DestroySessionCommand extends PlayerCommand {
   public DestroySessionCommand(JPremiumVelocity plugin2) {
      super(plugin2, "destroySession");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "destroySessionErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "destroySessionErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "destroySessionErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "destroySessionErrorUserNotLogged");
      } else if (!user2.hasSession()) {
         this.messageService.sendMessage(user2, "destroySessionErrorUserHasNotSession");
      } else if (args.length != 0) {
         this.messageService.sendMessage(user2, "destroySessionErrorUsage");
      } else {
         user2.setSessionExpires((Instant)null);
         this.messageService.sendMessage(user2, "destroySessionSuccessSessionDestroyed");
         this.userRepository.updateUser(user2);
         this.plugin.fireEventAsync(new UserEvent.DestroySession(user2, player));
      }
   }
}
