package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.util.UUID;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class CrackedCommand extends PlayerCommand {
   public CrackedCommand(JPremium plugin2) {
      super(plugin2, "cracked");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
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
         this.executeWithConfirmation(user2, "crackedConfirmation", new CrackedCommand.a(this.plugin, user2));
      }
   }

   private static class a implements Runnable {
      private final JPremium a;
      private final UserProfile b;

      public a(JPremium plugin2, UserProfile user2) {
         this.a = plugin2;
         this.b = user2;
      }

      @Override
      public void run() {
         this.b.setPremiumId((UUID)null);
         this.a.getMessageService().disconnect(this.b, "crackedSuccessCrackedTurnedOn");
         this.a.getUserRepository().updateUser(this.b);
         this.a.callEventAsync(new UserEvent.Cracked(this.b, this.a.getPlayer(this.b)));
      }
   }
}
