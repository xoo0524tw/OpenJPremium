package com.jakub.jpremium.bungee.command.player;

import com.jakub.jpremium.bungee.command.PlayerCommand;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.time.Instant;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;

public class RegisterCommand extends PlayerCommand {
   public RegisterCommand(JPremium plugin2) {
      super(plugin2, "register");
   }

   @Override
   public void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args) {
      if (user2.isBedrock()) {
         this.messageService.sendMessage(user2, "registerErrorUserBedrock");
      } else if (user2.isPremium()) {
         this.messageService.sendMessage(user2, "registerErrorUserPremium");
      } else if (user2.isRegistered()) {
         this.messageService.sendMessage(user2, "registerErrorUserAlreadyRegistered");
      } else {
         boolean flag = this.config.getBoolean("confirmPassword");
         boolean flag2 = this.config.getBoolean("verifyCaptchaCode");
         int num = this.config.getInt("automaticSessionTime");
         int num2 = this.config.getInt("maximumUserProfilesPerAddress");
         int num3 = flag2 && flag ? 3 : (!flag2 && !flag ? 1 : 2);
         String str = this.config.getString("safePasswordPattern");
         PasswordHasher.Algorithm algorithm = this.config.getEnum(PasswordHasher.Algorithm.class, "passwordHashingAlgorithm");
         if (args.length != num3) {
            this.messageService.sendMessage(user2, "registerErrorUsage");
         } else if (!args[0].equals(args[flag ? 1 : 0])) {
            this.messageService.sendMessage(user2, "registerErrorDifferentPasswords");
         } else if (!args[0].matches(str)) {
            this.messageService.sendMessage(user2, "registerErrorUnsafePassword");
         } else if (args[0].toLowerCase().contains(player.getName().toLowerCase())) {
            this.messageService.sendMessage(user2, "registerErrorPasswordContainsNickname");
         } else if (this.plugin.getBlockedPasswords().contains(args[0].toLowerCase())) {
            this.messageService.sendMessage(user2, "registerErrorPasswordTooWeak");
         } else if (flag2 && !user2.getCaptchaCode().equals(args[flag ? 2 : 1])) {
            this.messageService.sendMessage(user2, "registerErrorWrongCaptchaCode");
         } else {
            Instant instant = Instant.now();
            Instant instant2 = instant.plusSeconds(num * 60);
            Server server = player.getServer();
            String str2 = player.getAddress().getAddress().getHostAddress();
            String str3 = PasswordHasher.hash(algorithm, args[0]);
            if (num2 > 0 && num2 <= this.userRepository.findByAddress(str2).size()) {
               this.messageService.sendMessage(user2, "registerErrorUserHasTooManyAccounts");
            } else {
               user2.setLogged(true);
               user2.setAuthDeadlineMillis(0L);
               user2.setHashedPassword(str3);
               user2.setLastAddress(str2);
               user2.setLastSeen(instant);
               user2.setFirstAddress(str2);
               user2.setFirstSeen(instant);
               if (num > 0) {
                  user2.setSessionExpires(instant2);
               }

               this.messageService.clearActionBar(user2);
               this.messageService.clearBossBar(user2);
               this.messageService.sendTitleAndChat(user2, "registerSuccessRegistered");
               this.serverConnector.sendBackendState(user2, server);
               this.serverConnector.connectToMainServer(user2);
               this.userRepository.updateUser(user2);
               this.plugin.callEventAsync(new UserEvent.Register(user2, player));
               if (user2.hasSession()) {
                  this.plugin.callEventAsync(new UserEvent.StartSession(user2, player));
               }
            }
         }
      }
   }
}
