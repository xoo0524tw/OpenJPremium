package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.AdminCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.util.UUID;
import net.md_5.bungee.api.CommandSender;

public class ForceCrackedCommand extends AdminCommand {
   public ForceCrackedCommand(JPremium plugin2) {
      super(plugin2, "forceCracked");
   }

   @Override
   public void handleAdminCommand(CommandSender sender, UserProfile user2, String... args) {
      UniqueIdType uniqueIdType = this.config.getEnum(UniqueIdType.class, "uniqueIdsType");
      if (!uniqueIdType.usesRealUniqueId()) {
         this.messageService.sendMessage(sender, "forceCrackedErrorFeatureDisabled");
      } else if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceCrackedErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceCrackedErrorUserNotExist");
      } else if (user2.isBedrock()) {
         this.messageService.sendMessage(sender, "forceCrackedErrorUserBedrock");
      } else if (!user2.isPremium()) {
         this.messageService.sendMessage(sender, "forceCrackedUserAlreadyCracked");
      } else if (!user2.hasHashedPassword()) {
         this.messageService.sendMessage(sender, "forceCrackedUserHasNotPassword");
      } else {
         user2.setPremiumId((UUID)null);
         this.messageService.sendMessage(sender, "forceCrackedSuccessCrackedTurnedOn");
         this.messageService.disconnect(user2, "crackedSuccessCrackedTurnedOn");
         this.userRepository.updateUser(user2);
         this.plugin.callEventAsync(new UserEvent.Cracked(user2, sender));
      }
   }
}
