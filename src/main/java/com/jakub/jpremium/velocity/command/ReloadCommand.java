package com.jakub.jpremium.velocity.command;

import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.RawCommand;
import com.velocitypowered.api.command.RawCommand.Invocation;
import java.io.IOException;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class ReloadCommand implements RawCommand {
   private final JPremiumVelocity a;

   public ReloadCommand(JPremiumVelocity plugin) {
      this.a = plugin;
   }

   public void execute(Invocation invocation) {
      try {
         this.a.getConfig().reload();
         this.a.getMessagesConfig().reload();
         this.a.loadBlockedPasswords();
         this.a.loadRecoveryTemplate();
         if (this.a.validateAccessToken()) {
            invocation.source()
               .sendMessage(
                  LegacyComponentSerializer.legacyAmpersand()
                     .deserialize(
                        "&8[&a&l»&8] &7JPremium configuration files have been reloaded! Please notice that some features require server re-join or server restart to reload!"
                     )
               );
         }
      } catch (IOException ex) {
         invocation.source()
            .sendMessage(
               LegacyComponentSerializer.legacyAmpersand()
                  .deserialize("&8[&c&l»&8] &7Could not reload JPremium configuration files! Please go to the BungeeCord console for more information!")
            );
         ex.printStackTrace();
      }
   }

   public boolean hasPermission(Invocation invocation) {
      return invocation.source().hasPermission("jpremium.command.reload");
   }
}
