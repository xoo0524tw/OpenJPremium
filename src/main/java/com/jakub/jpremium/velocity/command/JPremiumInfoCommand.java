package com.jakub.jpremium.velocity.command;

import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.velocitypowered.api.command.RawCommand;
import com.velocitypowered.api.command.RawCommand.Invocation;
import com.velocitypowered.api.plugin.PluginContainer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class JPremiumInfoCommand implements RawCommand {
   private final Component a;

   public JPremiumInfoCommand(JPremiumVelocity plugin2) {
      String str = ((PluginContainer)plugin2.getProxy().getPluginManager().getPlugin("jpremium").orElseThrow()).getDescription().getVersion().orElse("<unknown>");
      String str2 = String.format("&8[&a&l»&8] &7JPremium &a%s &7by &aJakubson", str);
      this.a = LegacyComponentSerializer.legacyAmpersand().deserialize(str2);
   }

   public void execute(Invocation invocation) {
      invocation.source().sendMessage(this.a);
   }
}
