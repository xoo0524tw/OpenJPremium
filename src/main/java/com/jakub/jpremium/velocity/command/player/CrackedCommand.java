package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;
import java.util.UUID;

public class CrackedCommand extends PlayerCommand {
   public CrackedCommand(JPremiumVelocity plugin2) {
      super(plugin2, "cracked");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      UniqueIdType uniqueIdType = this.config.getEnum(UniqueIdType.class, "uniqueIdsType");
      if (!uniqueIdType.usesRealUniqueId()) {
         this.messageService.sendMessage(user2, "crackedErrorFeatureDisabled");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "crackedErrorUserBedrock");
      } else if (!user2.isPremium()) {
         this.messageService.sendMessage(user2, "crackedErrorUserNotPremium");
      } else if (!user2.hasHashedPassword()) {
         this.messageService.sendMessage(user2, "crackedErrorUserHasNotPassword");
      } else if (args.length != 1) {
         this.messageService.sendMessage(user2, "crackedErrorUsage");
      } else if (!PasswordHasher.verify(args[0], user2.getHashedPassword())) {
         this.messageService.sendMessage(user2, "crackedErrorWrongPassword");
      } else {
         this.executeWithConfirmation(user2, "crackedConfirmation", () -> {
            user2.setPremiumId((UUID)null);
            this.messageService.disconnect(user2, "crackedSuccessCrackedTurnedOn");
            this.userRepository.updateUser(user2);
            this.plugin.fireEventAsync(new UserEvent.Cracked(user2, player));
         });
      }
   }
}
