package com.jakub.jpremium.velocity.command;

import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.proxy.api.resolver.Resolver;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.jakub.jpremium.velocity.VelocityMessageService;
import com.jakub.jpremium.velocity.VelocityServerConnector;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.command.SimpleCommand.Invocation;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.identity.Identity;

public abstract class VelocityCommand implements SimpleCommand {
   protected final JPremiumVelocity plugin;
   protected final ProxyServer proxy;
   protected final VelocityConfig config;
   protected final UserRepository userRepository;
   protected final VelocityMessageService messageService;
   protected final VelocityServerConnector serverConnector;
   protected final Resolver resolver;
   protected final String name;
   protected final String permission;

   public String getName() {
      return this.name;
   }

   public String getPermission() {
      return this.permission;
   }

   public void register() {
      this.proxy.getCommandManager().register(this.name, this, this.plugin.getCommandAliases(this.name));
   }

   protected VelocityCommand(JPremiumVelocity plugin2, String str, String str2) {
      this.plugin = plugin2;
      this.proxy = plugin2.getProxy();
      this.config = plugin2.getConfig();
      this.userRepository = plugin2.getUserRepository();
      this.messageService = plugin2.getMessageService();
      this.serverConnector = plugin2.getServerConnector();
      this.resolver = plugin2.getResolver();
      this.name = str;
      this.permission = str2;
   }

   public void execute(Invocation invocation) {
      this.plugin.runAsync(() -> {
         try {
            this.handleCommand(invocation.source(), (String[])invocation.arguments());
         } catch (Throwable ex) {
            this.plugin.getLogger().severe("An error occurred during processing %s command for %s".formatted(this.name, invocation.source().get(Identity.NAME)));
            ex.printStackTrace();
         }
      });
   }

   public boolean hasPermission(Invocation invocation) {
      return this.permission == null || invocation.source().hasPermission(this.permission);
   }

   public abstract void handleCommand(CommandSource sender, String[] args);
}
