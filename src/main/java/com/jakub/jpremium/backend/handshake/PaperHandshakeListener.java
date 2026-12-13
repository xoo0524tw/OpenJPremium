package com.jakub.jpremium.backend.handshake;

import com.jakub.jpremium.backend.BackendConfig;

import com.destroystokyo.paper.event.player.PlayerHandshakeEvent;
import java.util.logging.Logger;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

public class PaperHandshakeListener implements Listener {
   private final BackendConfig a;
   private final HandshakeValidator b;

   private PaperHandshakeListener(Logger logger, BackendConfig config) {
      this.a = config;
      this.b = new HandshakeValidator(logger, config);
   }

   public static void register(Plugin plugin2, Logger logger, BackendConfig config) {
      plugin2.getServer().getPluginManager().registerEvents(new PaperHandshakeListener(logger, config), plugin2);
   }

   @EventHandler(priority = EventPriority.LOW)
   public void a(PlayerHandshakeEvent event2) {
      String str = event2.getOriginalHandshake();
      HandshakeValidator.Result result = this.b.validate(str);
      if (result.isValid()) {
         event2.setServerHostname("");
         event2.setUniqueId(result.getUniqueId());
         event2.setSocketAddressHostname(result.getHost());
         event2.setPropertiesJson(result.getPropertiesJson());
      } else {
         event2.setFailed(true);
         event2.setFailMessage(this.a.getDisconnectionMessage());
      }
   }
}
