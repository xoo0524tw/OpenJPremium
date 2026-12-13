package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.JPremium;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.connection.InitialHandler;
import net.md_5.bungee.event.EventHandler;

public class BungeePreLoginListener implements Listener {
   private final JPremium a;
   private final Field b;
   private static final Map<String, Boolean> c = new ConcurrentHashMap<>();

   public static Map<String, Boolean> a() {
      return c;
   }

   public BungeePreLoginListener(JPremium plugin2) {
      this.a = plugin2;
      this.b = a(plugin2.getLogger());
   }

   private static Field a(Logger logger) {
      try {
         Field field = InitialHandler.class.getDeclaredField("loginRequest");
         field.setAccessible(true);
         return field;
      } catch (NoSuchFieldException ex) {
         logger.warning("Could not find loginRequest filed in InitialHandler! You are using an old proxy or your fork does not have that field?");
         return null;
      }
   }

   @EventHandler(priority = 127)
   public void a(PreLoginEvent event2) {
      if (!event2.isCancelled() && event2.getConnection().isConnected()) {
         event2.registerIntent(this.a);
         this.a.runAsync(new BungeePreLoginTask(this.a, event2, this.b));
      }
   }
}
