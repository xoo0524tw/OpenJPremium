package com.jakub.jpremium.bungee.command;

import com.jakub.jpremium.bungee.JPremium;
import java.io.IOException;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;

public class ReloadCommand extends Command {
   private final JPremium a;

   public ReloadCommand(JPremium plugin2) {
      super("jreload", "jpremium.command.reload", new String[0]);
      this.a = plugin2;
   }

   public void execute(CommandSender sender, String[] args) {
      try {
         this.a.getConfig().reload();
         this.a.getMessagesConfig().reload();
         this.a.loadBlockedPasswords();
         this.a.loadRecoveryTemplate();
         if (this.a.validateAccessToken()) {
            sender.sendMessage(
               TextComponent.fromLegacyText(
                  ChatColor.translateAlternateColorCodes(
                     '&',
                     "&8[&a&l»&8] &7JPremium configuration files have been reloaded! Please notice that some features require server re-join or server restart to reload!"
                  )
               )
            );
         }
      } catch (IOException ex) {
         sender.sendMessage(
            TextComponent.fromLegacyText(
               ChatColor.translateAlternateColorCodes(
                  '&', "&8[&c&l»&8] &7Could not reload JPremium configuration files! Please go to the BungeeCord console for more information!"
               )
            )
         );
         ex.printStackTrace();
      }
   }
}
