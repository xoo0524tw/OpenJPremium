package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.time.Instant;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class UnregisterCommand extends PlayerCommand {
   public UnregisterCommand(JPremium plugin2) {
      super(plugin2, "unregister");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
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
         this.executeWithConfirmation(user2, "unregisterConfirmation", new UnregisterCommand.a(this.plugin, user2));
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
         this.b.setLogged(false);
         this.b.setHashedPassword((String)null);
         this.b.setVerificationToken(null);
         this.b.setEmailAddress((String)null);
         this.b.setSessionExpires((Instant)null);
         this.b.setLastAddress(null);
         this.b.setLastSeen((Instant)null);
         this.b.setFirstAddress(null);
         this.b.setFirstSeen((Instant)null);
         this.b.setPendingVerificationToken(null);
         this.b.setCaptchaCode(null);
         this.a.getMessageService().disconnect(this.b, "unregisterSuccessUnregistered");
         this.a.getUserRepository().updateUser(this.b);
         this.a.callEventAsync(new UserEvent.Unregister(this.b, this.a.getPlayer(this.b)));
      }
   }
}
