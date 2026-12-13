package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.command.CommandExecuteEvent.CommandResult;
import com.velocitypowered.api.proxy.Player;
import java.util.List;
import java.util.Objects;

public class VelocityCommandListener {
   private final VelocityConfig a;
   private final UserManager b;

   public VelocityCommandListener(JPremiumVelocity plugin) {
      this.a = plugin.getConfig();
      this.b = plugin.getUserManager();
   }

   @Subscribe
   public void a(CommandExecuteEvent event2) {
      if (event2.getCommandSource() instanceof Player) {
         Player player = (Player)event2.getCommandSource();
         UserProfile user2 = this.b.getByUniqueId(player.getUniqueId()).orElse(null);
         if (Objects.isNull(user2)) {
            event2.setResult(CommandResult.denied());
            return;
         }

         if (!user2.isLogged()) {
            List list = this.a.getStringList("logoutUserCommands");
            if (!list.contains(this.b(event2))) {
               event2.setResult(CommandResult.denied());
            }
         }
      }
   }

   private String b(CommandExecuteEvent event2) {
      return event2.getCommand().split(" ")[0];
   }
}
