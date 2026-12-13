package com.jakub.jpremium.bungee.command;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.TabExecutor;
import net.md_5.bungee.command.ConsoleCommandSender;

public abstract class AdminCommand extends BungeeCommand implements TabExecutor {
   public AdminCommand(JPremium plugin2, String str) {
      super(plugin2, str, "jpremium.command." + str);
   }

   @Override
   public void handleCommand(CommandSender sender, String[] args) {
      if (args.length < 1) {
         this.handleAdminCommand(sender, null, args);
      } else {
         try {
            String str = args[0];
            Optional optional = CommonUtil.tryParseUuid(str);
            Optional optional2;
            if (optional.isPresent()) {
               ProxiedPlayer player = this.proxy.getPlayer((UUID)optional.get());
               optional2 = player == null ? this.userRepository.findByUniqueId((UUID)optional.get()) : this.plugin.getUserManager().getByUniqueId((UUID)optional.get());
            } else {
               ProxiedPlayer player2 = this.proxy.getPlayer(str);
               optional2 = player2 == null ? this.userRepository.findByNickname(str) : this.plugin.getUserManager().getByUniqueId(player2.getUniqueId());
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

   public Iterable<String> onTabComplete(CommandSender sender, String[] args) {
      if (args.length != 1) {
         return Collections.emptyList();
      }

      String str = args[0].toLowerCase();
      return this.proxy
         .getPlayers()
         .stream()
         .<String>map(CommandSender::getName)
         .filter(val -> val.toLowerCase().startsWith(str))
         .collect(Collectors.toList());
   }

   public void executeProgrammatically(UserProfile user2, String... args) {
      this.handleAdminCommand(null, user2, CommonUtil.prependElement(args, user2.getLastNickname()));
   }

   public abstract void handleAdminCommand(CommandSender sender, UserProfile user2, String... args);

   private boolean a(CommandSender sender) {
      return !(sender instanceof ConsoleCommandSender);
   }

   private boolean a(UserProfile user2) {
      return this.config.getStringList("protectedAccounts").contains(user2.getUniqueId().toString());
   }
}
