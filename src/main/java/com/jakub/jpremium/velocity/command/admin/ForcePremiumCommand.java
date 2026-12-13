package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.proxy.api.resolver.Profile;
import com.jakub.jpremium.proxy.api.resolver.ResolverException;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;
import java.time.Instant;
import java.util.UUID;

public class ForcePremiumCommand extends AdminCommand {
   public ForcePremiumCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forcePremium");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      UniqueIdType uniqueIdType = this.config.getEnum(UniqueIdType.class, "uniqueIdsType");
      if (!uniqueIdType.usesRealUniqueId()) {
         this.messageService.sendMessage(sender, "forcePremiumErrorFeatureDisabled");
      } else if (args.length != 1) {
         this.messageService.sendMessage(sender, "forcePremiumErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forcePremiumErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forcePremiumErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forcePremiumErrorUserAlreadyPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forcePremiumErrorUserNotRegistered");
      } else if (user2.hasVerificationToken()) {
         this.messageService.sendMessage(user2, "forcePremiumErrorSecondFactorActivated");
      } else {
         String str = user2.getLastNickname();

         UUID uniqueId;
         try {
            uniqueId = this.resolver.fetchProfile(str).map(Profile::id).orElse(null);
         } catch (ResolverException ex) {
            this.messageService.sendMessage(sender, "forcePremiumErrorServersDown");
            return;
         }

         if (uniqueId == null) {
            this.messageService.sendMessage(sender, "forcePremiumErrorUserNotPremium");
         } else {
            UserProfile user3 = this.userRepository.findByPremiumId(uniqueId).orElse(null);
            if (user3 != null) {
               this.messageService.sendMessage(sender, "forcePremiumErrorUserAlreadyExists");
            } else {
               user2.setPremiumId(uniqueId);
               user2.setVerificationToken(null);
               user2.setSessionExpires((Instant)null);
               this.messageService.sendMessage(sender, "forcePremiumSuccessPremiumTurnedOn");
               this.messageService.disconnect(user2, "premiumSuccessPremiumTurnedOn");
               this.userRepository.updateUser(user2);
               this.plugin.fireEventAsync(new UserEvent.Premium(user2, sender));
            }
         }
      }
   }
}
