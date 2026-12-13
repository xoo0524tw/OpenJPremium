package com.jakub.jpremium.velocity.command;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import java.util.Locale;
import java.util.Optional;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public abstract class PlayerCommand extends VelocityCommand {
   private final Component j = LegacyComponentSerializer.legacyAmpersand()
      .deserialize("&cThat command can be only executed by a player! Alternative command: /force" + this.name.toLowerCase(Locale.ROOT));

   protected PlayerCommand(JPremiumVelocity plugin2, String str) {
      super(plugin2, str, null);
   }

   @Override
   public void handleCommand(CommandSource sender, String[] args) {
      if (sender instanceof Player player) {
         Optional optional = this.plugin.getUserManager().getByUniqueId(player.getUniqueId());
         if (optional.isEmpty()) {
            this.plugin.getLogger().warning("Could not execute command %s for player %s due to missing user!".formatted(this.getName(), player.getUsername()));
            return;
         }

         this.handlePlayerCommand(player, (UserProfile)optional.get(), args);
      } else {
         sender.sendMessage(this.j);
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

   public abstract void handlePlayerCommand(Player player, UserProfile user2, String[] args);
}
