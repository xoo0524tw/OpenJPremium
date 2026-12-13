package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class ConfirmCommand extends PlayerCommand {
   public ConfirmCommand(JPremium plugin) {
      super(plugin, "confirm");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
      if (!user2.hasPendingConfirmation()) {
         this.messageService.sendMessage(user2, "confirmNotWaiting");
      } else {
         user2.executeConfirmableCommand();
      }
   }
}
