package com.jakub.jpremium.velocity.command.player;

import com.jakub.jpremium.velocity.command.PlayerCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.proxy.Player;
import java.util.Map;

public class RequestPasswordRecoveryCommand extends PlayerCommand {
   public RequestPasswordRecoveryCommand(JPremiumVelocity plugin2) {
      super(plugin2, "requestPasswordRecovery");
   }

   @Override
   public void handlePlayerCommand(Player player, UserProfile user2, String[] args) {
      if (!user2.isRegistered()) {
         this.messageService.sendMessage(user2, "requestPasswordRecoveryErrorUserNotRegistered");
      } else if (!user2.hasHashedPassword()) {
         this.messageService.sendMessage(user2, "requestPasswordRecoveryErrorUserHasNotPassword");
      } else if (!user2.hasEmailAddress()) {
         this.messageService.sendMessage(user2, "requestPasswordRecoveryErrorUserHasNotEmailAddress");
      } else if (args.length != 1) {
         this.messageService.sendMessage(user2, "requestPasswordRecoveryErrorUsage");
      } else if (!user2.getEmailAddress().equalsIgnoreCase(args[0])) {
         this.messageService.sendMessage(user2, "requestPasswordRecoveryErrorWrongEmailAddress");
      } else if (user2.hasRecoveryCode()) {
         this.messageService.sendMessage(user2, "requestPasswordRecoveryErrorRecoveringDelay");
      } else {
         String str = CommonUtil.generateRecoveryCode();
         user2.setRecoveryCode(str);
         this.messageService.sendMessage(user2, "requestPasswordRecoverySuccessRequestedPasswordRecovery");
         this.userRepository.updateUser(user2);
         this.plugin.fireEventAsync(new UserEvent.RecoveryPassword(user2, player));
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
