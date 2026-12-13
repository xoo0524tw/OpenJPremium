package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;

public class ConfirmCommand extends PlayerCommand {
   public ConfirmCommand(JPremiumVelocity plugin) {
      super(plugin, "confirm");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (!user2.hasPendingConfirmation()) {
         this.messageService.sendMessage(user2, "confirmNotWaiting");
      } else {
         user2.executeConfirmableCommand();
      }
   }
}
