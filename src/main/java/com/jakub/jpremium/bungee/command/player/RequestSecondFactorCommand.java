package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class RequestSecondFactorCommand extends PlayerCommand {
   public RequestSecondFactorCommand(JPremium plugin2) {
      super(plugin2, "requestSecondFactor");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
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
         String str2 = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s", str, player.getName(), authKey.getKey(), str);

         try {
            String str3 = "https://api.qrserver.com/v1/create-qr-code/?size=256x256&data=" + URLEncoder.encode(str2, "UTF-8");
            BaseComponent component = this.messageService.formatMessage("requestSecondFactorSuccessSecondFactorRequested", "");
            component.setClickEvent(new ClickEvent(Action.OPEN_URL, str3));

            for (BaseComponent component2 : component.getExtra()) {
               component2.setClickEvent(new ClickEvent(Action.OPEN_URL, str3));
            }

            player.sendMessage(component);
            this.plugin.callEventAsync(new UserEvent.RequestSecondFactor(user2, player));
         } catch (UnsupportedEncodingException ex) {
            ex.printStackTrace();
         }
      }
   }
}
