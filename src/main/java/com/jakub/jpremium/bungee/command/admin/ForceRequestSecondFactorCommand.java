package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Objects;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public class ForceRequestSecondFactorCommand extends AdminCommand {
   public ForceRequestSecondFactorCommand(JPremium plugin2) {
      super(plugin2, "forceRequestSecondFactor");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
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
            BaseComponent component = this.messageService.formatMessage("requestSecondFactorSuccessSecondFactorRequested", "");
            component.setClickEvent(new ClickEvent(Action.OPEN_URL, str3));

            for (BaseComponent component2 : component.getExtra()) {
               component2.setClickEvent(new ClickEvent(Action.OPEN_URL, str3));
            }

            ProxiedPlayer player = this.plugin.getPlayer(user2);
            if (Objects.nonNull(player)) {
               player.sendMessage(component);
            }

            this.messageService.sendMessage(sender, "forceRequestSecondFactorSuccessSecondFactorRequested");
            this.plugin.callEventAsync(new UserEvent.RequestSecondFactor(user2, sender));
         } catch (UnsupportedEncodingException ex) {
            ex.printStackTrace();
         }
      }
   }
}
