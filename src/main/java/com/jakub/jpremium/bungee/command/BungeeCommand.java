package com.jakub.jpremium.bungee.command;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.BungeeMessageService;
import com.jakub.jpremium.bungee.BungeeServerConnector;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.proxy.api.resolver.Resolver;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.plugin.Command;

public abstract class BungeeCommand extends Command {
   protected final JPremium plugin;
   protected final ProxyServer proxy;
   protected final BungeeConfig config;
   protected final UserRepository userRepository;
   protected final BungeeMessageService messageService;
   protected final BungeeServerConnector serverConnector;
   protected final Resolver resolver;

   protected BungeeCommand(JPremium plugin2, String str, String str2) {
      super(str, str2, plugin2.getCommandAliases(str));
      this.plugin = plugin2;
      this.proxy = plugin2.getProxy();
      this.config = plugin2.getConfig();
      this.userRepository = plugin2.getUserRepository();
      this.messageService = plugin2.getMessageService();
      this.serverConnector = plugin2.getServerConnector();
      this.resolver = plugin2.getResolver();
   }

   public void execute(CommandSender sender, String[] args) {
      this.plugin.runAsync(() -> {
         try {
            this.handleCommand(sender, args);
         } catch (Throwable ex) {
            this.plugin.getLogger().severe("An error occurred during processing %s command for %s".formatted(this.getName(), sender.getName()));
            ex.printStackTrace();
         }
      });
   }

   public abstract void handleCommand(CommandSender sender, String[] args);
}
