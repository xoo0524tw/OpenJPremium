package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.time.Instant;
import net.md_5.bungee.api.CommandSender;

public class ForceUnregisterCommand extends AdminCommand {
   public ForceUnregisterCommand(JPremium plugin2) {
      super(plugin2, "forceUnregister");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceUnregisterErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceUnregisterErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceUnregisterErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceUnregisterErrorUserPremium");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceUnregisterErrorUserNotRegistered");
      } else {
         user2.setLogged(false);
         user2.setHashedPassword((String)null);
         user2.setVerificationToken(null);
         user2.setEmailAddress((String)null);
         user2.setSessionExpires((Instant)null);
         user2.setLastAddress(null);
         user2.setLastSeen((Instant)null);
         user2.setFirstAddress(null);
         user2.setFirstSeen((Instant)null);
         user2.setPendingVerificationToken(null);
         user2.setCaptchaCode(null);
         this.messageService.sendMessage(sender, "forceUnregisterSuccessUnregistered");
         this.messageService.disconnect(user2, "unregisterSuccessUnregistered");
         this.userRepository.updateUser(user2);
         this.plugin.callEventAsync(new UserEvent.Unregister(user2, sender));
      }
   }
}
