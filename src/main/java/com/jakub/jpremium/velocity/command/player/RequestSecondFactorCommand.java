package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.ClickEvent.Action;

public class RequestSecondFactorCommand extends PlayerCommand {
   public RequestSecondFactorCommand(JPremiumVelocity plugin2) {
      super(plugin2, "requestSecondFactor");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "requestSecondFactorErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "requestSecondFactorErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "requestSecondFactorErrorUserNotRegistered");
      } else if (!user2.isLogged()) {
         this.messageService.sendMessage(user2, "requestSecondFactorErrorUserNotLogged");
      } else if (user2.hasVerificationToken()) {
         this.messageService.sendMessage(user2, "requestSecondFactorErrorUserHasAlreadySecondFactor");
      } else if (args.length != 0) {
         this.messageService.sendMessage(user2, "requestSecondFactorErrorUsage");
      } else {
         GoogleAuthenticatorKey authKey = this.plugin.getGoogleAuthenticator().createCredentials();
         user2.setPendingVerificationToken(authKey.getKey());
         String str = this.config.getString("serverName");
         String str2 = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s", str, player.getUsername(), authKey.getKey(), str);

         try {
            String str3 = "https://api.qrserver.com/v1/create-qr-code/?size=256x256&data=" + URLEncoder.encode(str2, "UTF-8");
            Component component = this.messageService
               .formatMessage("requestSecondFactorSuccessSecondFactorRequested", "")
               .clickEvent(ClickEvent.clickEvent(Action.OPEN_URL, str3));
            player.sendMessage(component);
            this.plugin.fireEventAsync(new UserEvent.RequestSecondFactor(user2, player));
         } catch (UnsupportedEncodingException ex) {
            ex.printStackTrace();
         }
      }
   }
}
