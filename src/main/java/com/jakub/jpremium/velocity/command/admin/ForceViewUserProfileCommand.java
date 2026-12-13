package com.jakub.jpremium.velocity.command.admin;

import com.jakub.jpremium.velocity.command.AdminCommand;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class ForceViewUserProfileCommand extends AdminCommand {
   private static final DateTimeFormatter j = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

   public ForceViewUserProfileCommand(JPremiumVelocity plugin) {
      super(plugin, "forceViewUserProfile");
   }

   @Override
   public void handleAdminCommand(CommandSource sender, UserProfile user2, String... args) {
      if (args.length != 1) {
         this.messageService.sendMessage(sender, "forceViewUserProfileErrorUsage");
      } else if (user2 == null) {
         this.messageService.sendMessage(sender, "forceViewUserProfileErrorUserNotExist");
      } else {
         this.messageService
            .sendMessage(
               sender,
               user2,
               "forceViewUserProfileSuccessProfile",
               "%unique_id%",
               this.a(user2.getUniqueId()),
               "%premium_id%",
               this.a(user2.getPremiumId()),
               "%nickname%",
               this.a(user2.getLastNickname()),
               "%hashed_password%",
               this.a(user2.getHashedPassword()),
               "%email_address%",
               this.a(user2.getEmailAddress()),
               "%session_expires%",
               this.a(user2.getSessionExpires()),
               "%last_server%",
               this.a(user2.getLastServer()),
               "%last_address%",
               this.a(user2.getLastAddress()),
               "%last_seen%",
               this.a(user2.getLastSeen()),
               "%first_address%",
               this.a(user2.getFirstAddress()),
               "%first_seen%",
               this.a(user2.getFirstSeen())
            );
      }
   }

   private String a(Instant instant) {
      return instant != null
         ? j.format(instant)
         : LegacyComponentSerializer.legacyAmpersand().serialize(this.messageService.formatMessage("forceViewUserProfileSuccessNoData", ""));
   }

   private String a(Object obj) {
      return obj != null
         ? obj.toString()
         : LegacyComponentSerializer.legacyAmpersand().serialize(this.messageService.formatMessage("forceViewUserProfileSuccessNoData", ""));
   }
}
