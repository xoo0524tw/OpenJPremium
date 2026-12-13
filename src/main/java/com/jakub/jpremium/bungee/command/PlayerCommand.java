package com.jakub.jpremium.bungee.command;

import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserProfile;
import java.util.Optional;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.ProxiedPlayer;

public abstract class PlayerCommand extends BungeeCommand {
   private final BaseComponent h = TextComponent.fromLegacy(
      "§cThat command can be only executed by a player! Alternative command: /force" + this.getName().toLowerCase()
   );

   public PlayerCommand(JPremium plugin2, String str) {
      super(plugin2, str, null);
   }

   @Override
   public void handleCommand(CommandSender sender, String[] args) {
      if (sender instanceof ProxiedPlayer player) {
         Optional optional = this.plugin.getUserManager().getByUniqueId(player.getUniqueId());
         if (optional.isEmpty()) {
            this.plugin.getLogger().warning("Could not execute command %s for player %s due to missing user!".formatted(this.getName(), player.getName()));
            return;
         }

         this.handlePlayerCommand(player, (UserProfile)optional.get(), args);
      } else {
         sender.sendMessage(this.h);
      }
   }

   protected void executeWithConfirmation(UserProfile user2, String str, Runnable task) {
      if (this.config.getBoolean("riskyCommandsConfirmation")) {
         this.messageService.sendMessage(user2, str);
         user2.setConfirmableCommand(task);
      } else {
         task.run();
      }
   }

   public abstract void handlePlayerCommand(ProxiedPlayer player, UserProfile user2, String[] args);
}
