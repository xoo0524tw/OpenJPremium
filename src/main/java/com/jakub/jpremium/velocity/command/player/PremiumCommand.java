package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.proxy.api.resolver.Profile;
import com.jakub.jpremium.proxy.api.resolver.ResolverException;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;
import java.time.Instant;
import java.util.UUID;

public class PremiumCommand extends PlayerCommand {
   public PremiumCommand(JPremiumVelocity plugin2) {
      super(plugin2, "premium");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      UniqueIdType uniqueIdType = this.config.getEnum(UniqueIdType.class, "uniqueIdsType");
      if (!uniqueIdType.usesRealUniqueId()) {
         this.messageService.sendMessage(user2, "premiumErrorFeatureDisabled");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "premiumErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "premiumErrorUserAlreadyPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "premiumErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "premiumErrorUserNotLogged");
      } else if (args.length != 1) {
         this.messageService.sendMessage(user2, "premiumErrorUsage");
      } else if (!PasswordHasher.verify(args[0], user2.getHashedPassword())) {
         this.messageService.sendMessage(user2, "premiumErrorWrongPassword");
      } else if (user2.hasVerificationToken()) {
         this.messageService.sendMessage(user2, "premiumErrorSecondFactorActivated");
      } else {
         UUID uniqueId;
         try {
            uniqueId = this.resolver.fetchProfile(player.getUsername()).map(Profile::id).orElse(null);
         } catch (ResolverException ex) {
            this.messageService.sendMessage(user2, "premiumErrorServersDown");
            return;
         }

         if (uniqueId == null) {
            this.messageService.sendMessage(user2, "premiumErrorUserNotPremium");
         } else {
            UserProfile user3 = this.userRepository.findByPremiumId(uniqueId).orElse(null);
            if (user3 != null) {
               this.messageService.sendMessage(user2, "premiumErrorUserAlreadyExists");
            } else {
               this.executeWithConfirmation(user2, "premiumConfirmation", () -> {
                  user2.setPremiumId(uniqueId);
                  user2.setVerificationToken(null);
                  user2.setSessionExpires((Instant)null);
                  this.messageService.disconnect(user2, "premiumSuccessPremiumTurnedOn");
                  this.userRepository.updateUser(user2);
                  this.plugin.fireEventAsync(new UserEvent.Premium(user2, player));
               });
            }
         }
      }
   }
}
