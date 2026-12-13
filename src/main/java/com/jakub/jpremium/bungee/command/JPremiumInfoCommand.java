package com.jakub.jpremium.bungee.command;

import com.jakub.jpremium.bungee.JPremium;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.plugin.Command;
import net.md_5.bungee.api.plugin.PluginDescription;

public class JPremiumInfoCommand extends Command {
   private final BaseComponent[] a;

   public JPremiumInfoCommand(JPremium plugin2) {
      super("jbungee", "", new String[]{"jpremium"});
      PluginDescription pluginDescription = plugin2.getDescription();
      String str = pluginDescription.getVersion();
      String str2 = String.format(ChatColor.translateAlternateColorCodes('&', "&8[&a&l»&8] &7JPremium &a%s &7by &aJakubson"), str);
      this.a = TextComponent.fromLegacyText(str2);
   }

   public void execute(CommandSender sender, String[] args) {
      sender.sendMessage(this.a);
   }
}
