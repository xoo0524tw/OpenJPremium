package com.jakub.jpremium.bungee.command.admin;

import com.jakub.jpremium.bungee.command.BungeeCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import java.util.Collection;
import net.md_5.bungee.api.CommandSender;

public class ForceViewUserProfilesCommand extends BungeeCommand {
   public ForceViewUserProfilesCommand(JPremium plugin) {
      super(plugin, "forceViewUserProfiles", "jpremium.command.forceViewUserProfiles");
   }

   @Override
   public void handleCommand(CommandSender sender, String[] args) {
      if (args.length < 1) {
         this.messageService.sendMessage(sender, "forceViewUserProfilesErrorUsage");
      } else {
         String str = args[0];
         this.messageService.sendMessage(sender, "forceViewUserProfilesLoadingProfiles");
         Collection<UserProfile> collection = this.userRepository.findByAddress(str);
         if (collection.isEmpty()) {
            this.messageService.sendMessage(sender, "forceViewUserProfilesErrorUsersNotExist");
         } else {
            this.messageService.sendMessage(sender, "forceViewUserProfilesSuccessHeader");
            int num = 1;

            for (UserProfile user2 : collection) {
               this.messageService
                  .sendMessage(
                     sender,
                     user2.getLastNickname(),
                     "forceViewUserProfilesSuccessProfile",
                     "%ordinal%",
                     String.valueOf(num++),
                     "%unique_id%",
                     user2.getUniqueId().toString(),
                     "%premium_id%",
                     user2.getPremiumId() != null ? user2.getPremiumId().toString() : "-",
                     "%email_address%",
                     user2.getEmailAddress() != null ? user2.getEmailAddress() : "-",
                     "%session_expires%",
                     user2.getSessionExpires() != null ? user2.getSessionExpires().toString() : "-",
                     "%last_server%",
                     user2.getLastServer() != null ? user2.getLastServer() : "-",
                     "%last_address%",
                     user2.getLastAddress() != null ? user2.getLastAddress() : "-",
                     "%last_seen%",
                     user2.getLastSeen() != null ? user2.getLastSeen().toString() : "-",
                     "%first_address%",
                     user2.getFirstAddress() != null ? user2.getFirstAddress() : "-",
                     "%first_seen%",
                     user2.getFirstSeen() != null ? user2.getFirstSeen().toString() : "-"
                  );
            }
         }
      }
   }
}
