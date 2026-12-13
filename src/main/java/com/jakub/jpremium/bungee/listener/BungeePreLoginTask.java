package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.BungeeMessageService;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.exception.LoginCompletedException;
import com.jakub.jpremium.common.exception.LoginDeniedException;
import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import com.jakub.jpremium.proxy.api.resolver.Profile;
import com.jakub.jpremium.proxy.api.resolver.Resolver;
import com.jakub.jpremium.proxy.api.resolver.ResolverException;
import java.lang.reflect.Field;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.PreLoginEvent;
import net.md_5.bungee.protocol.packet.LoginRequest;

public class BungeePreLoginTask implements Runnable {
   private final JPremium a;
   private final ProxyServer b;
   private final BungeeConfig c;
   private final UserRepository d;
   private final BungeeMessageService e;
   private final Resolver f;
   private final PreLoginEvent g;
   private final PendingConnection h;
   private final Field i;
   private String j;
   private UUID k;
   private UUID l;

   public BungeePreLoginTask(JPremium plugin, PreLoginEvent event2, Field field) {
      this.a = plugin;
      this.b = plugin.getProxy();
      this.c = plugin.getConfig();
      this.d = plugin.getUserRepository();
      this.e = plugin.getMessageService();
      this.f = plugin.getResolver();
      this.g = event2;
      this.h = event2.getConnection();
      this.j = this.h.getName();
      this.k = this.h.getUniqueId();
      this.i = field;
   }

   @Override
   public void run() {
      try {
         this.a();
         this.b();
         this.c();
         this.d();
         this.e();
         return;
      } catch (LoginCompletedException ex) {
         return;
      } catch (LoginDeniedException ex2) {
         BaseComponent component = this.e.formatMessage(ex2.getMessageKey(), ex2.getNickname());
         this.g.setReason(component);
         this.g.setCancelled(true);
         return;
      } catch (Throwable ex3) {
         if (ex3.getCause() == null || !(ex3.getCause().getCause() instanceof SQLIntegrityConstraintViolationException)) {
            BaseComponent component2 = this.e.formatMessage("preLoginErrorUserCannotBeLoaded", this.j);
            this.g.setReason(component2);
            this.g.setCancelled(true);
            ex3.printStackTrace();
            return;
         }

         BaseComponent component3 = this.e.formatMessage("preLoginErrorUniqueIdCollision", this.j);
         this.g.setReason(component3);
         this.g.setCancelled(true);
         this.a.getLogger().warning("Could not create a user for " + this.j + " due to UUID collision with an another player! Details: " + ex3.getMessage());
      } finally {
         this.g.completeIntent(this.a);
      }
   }

   private void a() throws LoginDeniedException, LoginCompletedException {
      boolean flag = this.c.getBoolean("floodgateSupport");
      if (flag && this.k != null && this.k.getMostSignificantBits() == 0L) {
         UserProfile user2 = this.d.findByUniqueId(this.k).orElse(null);
         if (user2 != null) {
            if (!this.j.equals(user2.getLastNickname())) {
               user2.setLastNickname(this.j);
               this.d.updateUser(user2);
            }

            this.a.getUserManager().addUser(user2);
            throw new LoginCompletedException();
         } else {
            String str = this.h.getAddress().getAddress().getHostAddress();
            UserProfile user3 = new UserProfile(this.k);
            user3.setLastNickname(this.j);
            user3.setFirstAddress(str);
            user3.setFirstSeen(Instant.now());
            this.d.insertUser(user3);
            this.a.getUserManager().addUser(user3);
            this.a.callEventAsync(new UserEvent.Register(user3, null));
            throw new LoginCompletedException();
         }
      }
   }

   private void b() throws LoginDeniedException, LoginCompletedException {
      if (!CommonUtil.compileUsernamePattern(this.c.getString("allowedUsernamePattern")).matcher(this.j).matches()) {
         throw new LoginDeniedException("preLoginErrorInvalidNickname");
      }

      ProxiedPlayer player = this.b.getPlayer(this.j);
      if (player != null && player.isConnected()) {
         throw new LoginDeniedException("preLoginErrorAlreadyOnline");
      }
   }

   private void c() throws LoginDeniedException, LoginCompletedException {
      long value = System.currentTimeMillis();
      int num = this.c.getInt("automaticUnregisterTime");
      UserProfile user2 = this.d.findByNickname(this.j).orElse(null);
      if (user2 != null) {
         if (user2.isBedrock()) {
            throw new LoginDeniedException("preLoginErrorBedrockUser");
         }

         if (!user2.isPremium()) {
            String str = user2.getLastNickname();
            Timestamp timestamp = CommonUtil.toTimestamp(user2.getLastSeen());
            Timestamp timestamp2 = new Timestamp(value - num * 86400000L);
            if (this.j.equals(str)) {
               if (num > 0 && user2.isRegistered() && user2.hasLastSeen() && !timestamp2.before(timestamp)) {
                  user2.setHashedPassword((String)null);
                  user2.setEmailAddress((String)null);
                  user2.setSessionExpires((Instant)null);
                  user2.setLastAddress(null);
                  user2.setLastSeen((Instant)null);
                  user2.setFirstAddress(null);
                  user2.setFirstSeen((Instant)null);
                  this.h.setOnlineMode(false);
                  this.d.updateUser(user2);
                  this.a.callEventAsync(new UserEvent.Unregister(user2, null));
                  throw new LoginCompletedException();
               } else {
                  this.h.setOnlineMode(false);
                  this.a.getUserManager().addUser(user2);
                  throw new LoginCompletedException();
               }
            } else {
               throw new LoginDeniedException("preLoginErrorInvalidNicknameCases", str);
            }
         } else {
            this.h.setOnlineMode(true);
            this.a.getUserManager().addUser(user2);
            throw new LoginCompletedException();
         }
      }
   }

   private void d() throws LoginDeniedException, LoginCompletedException {
      try {
         this.l = this.f.fetchProfile(this.j).map(Profile::id).orElse(null);
      } catch (ResolverException ex) {
         this.a.getLogger().warning("Unexpected error occurred during fetching a profile: " + ex.getMessage());
         throw new LoginDeniedException("preLoginErrorServersDown");
      }

      UserProfile user2 = this.l != null ? this.d.findByPremiumId(this.l).orElse(null) : null;
      if (user2 != null) {
         user2.setLastNickname(this.j);
         this.d.updateUser(user2);
         this.h.setOnlineMode(true);
         this.a.getUserManager().addUser(user2);
         throw new LoginCompletedException();
      }
   }

   private void e() throws LoginDeniedException, LoginCompletedException, IllegalAccessException {
      boolean flag = this.c.getBoolean("registerOnWebsite");
      boolean flag2 = this.c.getBoolean("registerPremiumUsers");
      boolean flag3 = this.c.getBoolean("secondLoginCracked");
      boolean flag4 = this.c.getBoolean("detectPremiumUniqueIdsInHandshake");
      this.l = flag2 ? this.l : null;
      UniqueIdType uniqueIdType = this.c.getEnum(UniqueIdType.class, "uniqueIdsType");
      UUID uniqueId = uniqueIdType.equals(UniqueIdType.FIXED) ? UUID.randomUUID() : (uniqueIdType.equals(UniqueIdType.OFFLINE) ? CommonUtil.offlineUuid(this.j) : this.l);
      UUID uniqueId2 = uniqueIdType.equals(UniqueIdType.FIXED) ? UUID.randomUUID() : CommonUtil.offlineUuid(this.j);
      String str = this.h.getAddress().getAddress().getHostAddress();
      if (flag4 && this.f()) {
         this.a(uniqueId, str);
         throw new LoginCompletedException();
      }

      if (flag) {
         if (this.l != null) {
            this.a(uniqueId, str);
            throw new LoginCompletedException();
         } else {
            throw new LoginDeniedException("preLoginErrorRegisterAtWebsite");
         }
      } else if (this.l != null) {
         if (flag3) {
            String str2 = this.j + str;
            if (BungeePreLoginListener.a().containsKey(str2)) {
               if (BungeePreLoginListener.a().get(str2)) {
                  this.a(uniqueId, str);
               } else {
                  this.a(uniqueId2);
               }

               BungeePreLoginListener.a().remove(str2);
            } else {
               BungeePreLoginListener.a().put(str2, Boolean.FALSE);
               this.h.setOnlineMode(true);
            }

            throw new LoginCompletedException();
         } else {
            this.a(uniqueId, str);
            throw new LoginCompletedException();
         }
      } else {
         this.a(uniqueId2);
         throw new LoginCompletedException();
      }
   }

   private boolean f() throws IllegalAccessException {
      if (this.i != null && this.h.getVersion() >= 760) {
         LoginRequest loginRequest = (LoginRequest)this.i.get(this.h);
         return loginRequest != null && loginRequest.getUuid() != null && loginRequest.getUuid().equals(this.l);
      } else {
         return false;
      }
   }

   private void a(UUID uniqueId, String str) {
      UserProfile user2 = new UserProfile(uniqueId);
      user2.setPremiumId(this.l);
      user2.setLastNickname(this.j);
      user2.setFirstAddress(str);
      user2.setFirstSeen(Instant.now());
      this.d.insertUser(user2);
      this.a.getUserManager().addUser(user2);
      this.h.setOnlineMode(true);
      this.a.callEventAsync(new UserEvent.Register(user2, null));
   }

   private void a(UUID uniqueId) {
      UserProfile user2 = new UserProfile(uniqueId);
      user2.setLastNickname(this.j);
      this.d.insertUser(user2);
      this.a.getUserManager().addUser(user2);
      this.h.setOnlineMode(false);
   }
}
