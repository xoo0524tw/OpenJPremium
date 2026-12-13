package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.BungeeMessageService;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import java.lang.reflect.Field;
import java.util.Objects;
import java.util.UUID;
import java.util.logging.Logger;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.event.LoginEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.connection.InitialHandler;
import net.md_5.bungee.event.EventHandler;
import net.md_5.bungee.protocol.packet.Handshake;

public class BungeeLoginListener implements Listener {
   private final JPremium a;
   private final BungeeConfig b;
   private final UserRepository c;
   private final BungeeMessageService d;
   private final boolean e;
   private final Logger f;
   private final UserManager g;
   private final Field h;
   private final Field i;

   public BungeeLoginListener(JPremium plugin2) {
      this.a = plugin2;
      this.b = plugin2.getConfig();
      this.c = plugin2.getUserRepository();
      this.d = plugin2.getMessageService();
      this.e = plugin2.getProxy().getPluginManager().getPlugin("BungeeGuard") != null || this.b.getBoolean("accessTokenDisabled");
      this.f = plugin2.getLogger();
      this.g = plugin2.getUserManager();
      this.h = this.a(this.f);
      this.i = this.b(this.f);
   }

   private Field a(Logger logger) {
      try {
         return InitialHandler.class.getDeclaredField("uniqueId");
      } catch (NoSuchFieldException ex) {
         logger.severe("Could not find uniqueId filed in InitialHandler! JPremium will not work correctly!");
         return null;
      }
   }

   private Field b(Logger logger) {
      try {
         return InitialHandler.class.getDeclaredField("rewriteId");
      } catch (NoSuchFieldException ex) {
         logger.warning("Could not find rewriteId filed in InitialHandler! You are using an old proxy or your fork does not have that field?");
         return null;
      }
   }

   @EventHandler(priority = -128)
   public void a(LoginEvent event2) {
      PendingConnection connection2 = event2.getConnection();
      String str = connection2.getAddress().getAddress().getHostAddress();
      String str2 = connection2.getName();
      String str3 = str2 + str;
      BaseComponent component = this.d.formatMessage("preLoginPremiumVerification", str2);
      BaseComponent component2 = this.d.formatMessage("preLoginErrorUserNotLoaded", str2);
      if (BungeePreLoginListener.a().containsKey(str3)) {
         BungeePreLoginListener.a().put(str3, Boolean.TRUE);
         event2.setReason(component);
         event2.setCancelled(true);
      } else {
         UserProfile user2 = this.g.getByNickname(str2).orElse(null);
         String str4 = this.b.getString("accessToken");
         InitialHandler handler = (InitialHandler)connection2;
         Handshake handshake = handler.getHandshake();
         if (user2 != null) {
            if (user2.isPremium()) {
               UUID uniqueId = user2.getPremiumId();
               UUID uniqueId2 = connection2.getUniqueId();
               if (!uniqueId.equals(uniqueId2)) {
                  user2.setLastNickname((String)null);
                  this.a.runAsync(() -> this.c.updateUser(user2));
                  event2.setReason(TextComponent.fromLegacy("[Authorization] Please re-join to the server", ChatColor.GREEN));
                  event2.setCancelled(true);
                  return;
               }
            }

            UUID uniqueId3 = user2.getUniqueId();

            try {
               if (Objects.nonNull(this.h)) {
                  this.h.setAccessible(true);
                  this.h.set(handler, uniqueId3);
               }

               if (Objects.nonNull(this.i)) {
                  this.i.setAccessible(true);
                  this.i.set(handler, uniqueId3);
               }
            } catch (IllegalAccessException ex) {
               throw new RuntimeException(ex);
            }

            if (!this.e) {
               handshake.setHost(str4);
               handshake.setPort(0);
            }
         } else {
            event2.setReason(component2);
            event2.setCancelled(true);
         }
      }
   }
}
