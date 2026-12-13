package com.jakub.jpremium.velocity.command;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.ConsoleCommandSource;
import com.velocitypowered.api.proxy.Player;
import java.util.Optional;
import java.util.UUID;

public abstract class AdminCommand extends VelocityCommand {
   protected AdminCommand(JPremiumVelocity plugin2, String str) {
      super(plugin2, str, "jpremium.command." + str);
   }

   @Override
   public void handleCommand(CommandSource sender, String[] args) {
      if (args.length < 1) {
         this.handleAdminCommand(sender, null, args);
      } else {
         try {
            String str = args[0];
            Optional optional = CommonUtil.tryParseUuid(str);
            Optional optional2;
            if (optional.isPresent()) {
               Optional optional3 = this.proxy.getPlayer((UUID)optional.get());
               optional2 = optional3.isEmpty() ? this.userRepository.findByUniqueId((UUID)optional.get()) : this.plugin.getUserManager().getByUniqueId((UUID)optional.get());
            } else {
               Optional optional4 = this.proxy.getPlayer(str);
               optional2 = optional4.isEmpty()
                  ? this.userRepository.findByNickname(str)
                  : this.plugin.getUserManager().getByUniqueId(((Player)optional4.get()).getUniqueId());
            }

            if (optional2.isPresent() && this.a(sender) && this.a((UserProfile)optional2.get())) {
               this.messageService.sendMessage(sender, "forceForbiddenProtectedAccount");
               return;
            }

            this.handleAdminCommand(sender, (UserProfile)optional2.orElse(null), args);
         } catch (Throwable ex) {
            ex.printStackTrace();
         }
      }
   }

   private boolean a(CommandSource sender) {
      return !(sender instanceof ConsoleCommandSource);
   }

   private boolean a(UserProfile user2) {
      return this.config.getStringList("protectedAccounts").contains(user2.getUniqueId().toString());
   }

   public void executeProgrammatically(UserProfile user2, String... args) {
      this.handleAdminCommand(null, user2, CommonUtil.prependElement(args, user2.getLastNickname()));
   }

   public abstract void handleAdminCommand(CommandSource sender, UserProfile user2, String... args);
}
