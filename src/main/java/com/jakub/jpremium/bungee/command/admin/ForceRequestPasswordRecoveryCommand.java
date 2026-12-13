package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.util.Map;
import net.md_5.bungee.api.CommandSender;

public class ForceRequestPasswordRecoveryCommand extends AdminCommand {
   public ForceRequestPasswordRecoveryCommand(JPremium plugin2) {
      super(plugin2, "forceRequestPasswordRecovery");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceRequestPasswordRecoveryErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceRequestPasswordRecoveryErrorUserNotExist");
      } else if (!user2.isRegistered()) {
         this.messageService.sendMessage(sender, "forceRequestPasswordRecoveryErrorUserNotRegistered");
      } else if (!user2.hasHashedPassword()) {
         this.messageService.sendMessage(sender, "forceRequestPasswordRecoveryErrorUserHasNotPassword");
      } else if (!user2.hasEmailAddress()) {
         this.messageService.sendMessage(sender, "forceRequestPasswordRecoveryErrorUserHasNotEmailAddress");
      } else {
         String str = CommonUtil.generateRecoveryCode();
         user2.setRecoveryCode(str);
         this.messageService.sendMessage(sender, "forceRequestPasswordRecoverySuccessRequestedPasswordRecovery");
         this.messageService.sendMessage(user2, "requestPasswordRecoverySuccessRequestedPasswordRecovery");
         this.userRepository.updateUser(user2);
         this.plugin.callEventAsync(new UserEvent.RecoveryPassword(user2, sender));
         this.plugin
            .runAsync(
               () -> this.messageService
                  .sendEmail(
                     user2,
                     this.config.getString("passwordRecoverySubject"),
                     this.plugin.getRecoveryHtmlTemplate(),
                     Map.of("%code%", str, "%nickname%", user2.getLastNickname(), "%address%", user2.getLastAddress())
                  )
            );
      }
   }
}
