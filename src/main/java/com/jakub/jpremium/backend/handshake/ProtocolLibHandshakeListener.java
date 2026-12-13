package com.jakub.jpremium.backend.handshake;

import com.jakub.jpremium.backend.BackendConfig;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.PacketType.Protocol;
import com.comphenix.protocol.PacketType.Handshake.Client;
import com.comphenix.protocol.PacketType.Login.Server;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.injector.temporary.TemporaryPlayerFactory;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import java.util.logging.Logger;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class ProtocolLibHandshakeListener extends PacketAdapter {
   private final Logger a;
   private final BackendConfig b;
   private final HandshakeValidator c;

   private ProtocolLibHandshakeListener(Plugin plugin2, Logger logger, BackendConfig config) {
      super(plugin2, ListenerPriority.LOW, new PacketType[]{Client.SET_PROTOCOL});
      this.a = logger;
      this.b = config;
      this.c = new HandshakeValidator(logger, config);
   }

   public static void register(Plugin plugin2, Logger logger, BackendConfig config) {
      ProtocolLibrary.getProtocolManager().addPacketListener(new ProtocolLibHandshakeListener(plugin2, logger, config));
   }

   public void onPacketReceiving(PacketEvent event) {
      PacketContainer packet = event.getPacket();
      Protocol protocol2 = (Protocol)packet.getProtocols().read(0);
      String str = (String)packet.getStrings().read(0);
      if (protocol2 == Protocol.LOGIN) {
         HandshakeValidator.Result result = this.c.validate(str);
         if (result.isValid()) {
            packet.getStrings().write(0, result.formatForwardedHost());
         } else {
            packet.getStrings().write(0, "null");
            this.a(event.getPlayer());
         }
      }
   }

   private void a(Player player) {
      PacketContainer packet = new PacketContainer(Server.DISCONNECT);
      WrappedChatComponent wrappedChatComponent = WrappedChatComponent.fromText(this.b.getDisconnectionMessage());
      packet.getModifier().writeDefaults();
      packet.getChatComponents().write(0, wrappedChatComponent);
      ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);

      try {
         TemporaryPlayerFactory.getInjectorFromPlayer(player).disconnect(this.b.getDisconnectionMessage());
      } catch (NoClassDefFoundError ex) {
         this.a.severe("Your server probably uses an old version of ProtocolLib. Please update your ProtocolLib to version 5.0.0 or higher!");
         throw ex;
      }
   }
}
