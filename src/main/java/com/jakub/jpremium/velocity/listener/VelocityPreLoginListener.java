package com.jakub.jpremium.velocity.listener;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import java.time.Duration;

public class VelocityPreLoginListener {
   private final JPremiumVelocity b;
   private final VelocityConfig c;
   public static final Object a = new Object();
   private static final Cache<String, Object> d = CacheBuilder.newBuilder().expireAfterWrite(Duration.ofMinutes(5L)).build();

   public static Cache<String, Object> a() {
      return d;
   }

   public VelocityPreLoginListener(JPremiumVelocity plugin) {
      this.b = plugin;
      this.c = plugin.getConfig();
   }

   @Subscribe(order = PostOrder.LAST)
   public EventTask a(PreLoginEvent event2) {
      if (event2.getResult().isAllowed() && event2.getConnection().isActive()) {
         boolean flag = this.c.getBoolean("floodgateSupport");
         return flag && event2.getResult().isForceOfflineMode() ? null : EventTask.async(new VelocityPreLoginTask(this.b, event2));
      } else {
         return null;
      }
   }
}
