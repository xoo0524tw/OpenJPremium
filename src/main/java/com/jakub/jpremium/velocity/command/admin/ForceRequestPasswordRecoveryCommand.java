package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;
import java.util.Map;

public class ForceRequestPasswordRecoveryCommand extends AdminCommand {
   public ForceRequestPasswordRecoveryCommand(JPremiumVelocity plugin2) {
      super(plugin2, "forceRequestPasswordRecovery");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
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
         this.plugin.fireEventAsync(new UserEvent.RecoveryPassword(user2, sender));
         String str2 = this.config.getString("passwordRecoverySubject");
         String str3 = this.plugin.getRecoveryHtmlTemplate();
         this.plugin
            .runAsync(
               () -> this.messageService
                  .sendEmail(user2, str2, str3, Map.of("%code%", str, "%nickname%", user2.getLastNickname(), "%address%", user2.getLastAddress()))
            );
      }
   }
}
