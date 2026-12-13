package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.ClickEvent.Action;

public class ForceRequestSecondFactorCommand extends AdminCommand {
   public ForceRequestSecondFactorCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forceRequestSecondFactor");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceRequestSecondFactorErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceRequestSecondFactorErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceRequestSecondFactorErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceRequestSecondFactorErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceRequestSecondFactorErrorUserNotRegistered");
      } else if (user2.hasVerificationToken()) {
         this.messageService.sendMessage(sender, "forceRequestSecondFactorErrorUserHasAlreadySecondFactor");
      } else {
         GoogleAuthenticatorKey authKey = this.plugin.getGoogleAuthenticator().createCredentials();
         user2.setPendingVerificationToken(authKey.getKey());
         String str = this.config.getString("serverName");
         String str2 = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s", str, user2.getLastNickname(), authKey.getKey(), str);

         try {
            String str3 = "https://api.qrserver.com/v1/create-qr-code/?size=256x256&data=" + URLEncoder.encode(str2, "UTF-8");
            Component component = this.messageService
               .formatMessage("requestSecondFactorSuccessSecondFactorRequested", "")
               .clickEvent(ClickEvent.clickEvent(Action.OPEN_URL, str3));
            Player player = this.plugin.getPlayer(user2);
            if (player != null) {
               player.sendMessage(component);
            }

            this.messageService.sendMessage(sender, "forceRequestSecondFactorSuccessSecondFactorRequested");
            this.plugin.fireEventAsync(new UserEvent.RequestSecondFactor(user2, sender));
         } catch (UnsupportedEncodingException ex) {
            ex.printStackTrace();
         }
      }
   }
}
