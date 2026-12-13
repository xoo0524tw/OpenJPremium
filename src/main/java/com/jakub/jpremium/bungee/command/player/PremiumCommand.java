package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import com.jakub.jpremium.proxy.api.resolver.Profile;
import com.jakub.jpremium.proxy.api.resolver.ResolverException;
import java.time.Instant;
import java.util.UUID;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class PremiumCommand extends PlayerCommand {
   public PremiumCommand(JPremium plugin2) {
      super(plugin2, "premium");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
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
            uniqueId = this.resolver.fetchProfile(player.getName()).map(Profile::id).orElse(null);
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
               this.executeWithConfirmation(user2, "premiumConfirmation", new PremiumCommand.a(this.plugin, user2, uniqueId));
            }
         }
      }
   }

   private static class a implements Runnable {
      private final JPremium a;
      private final UserProfile b;
      private final UUID c;

      public a(JPremium plugin2, UserProfile user2, UUID uniqueId) {
         this.a = plugin2;
         this.b = user2;
         this.c = uniqueId;
      }

      @Override
      public void run() {
         this.b.setPremiumId(this.c);
         this.b.setVerificationToken(null);
         this.b.setSessionExpires((Instant)null);
         this.a.getMessageService().disconnect(this.b, "premiumSuccessPremiumTurnedOn");
         this.a.getUserRepository().updateUser(this.b);
         this.a.callEventAsync(new UserEvent.Premium(this.b, this.a.getPlayer(this.b)));
      }
   }
}
