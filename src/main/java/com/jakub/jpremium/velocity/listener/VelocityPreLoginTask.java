package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.exception.LoginCompletedException;
import com.jakub.jpremium.common.exception.LoginDeniedException;
import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.proxy.api.resolver.Profile;
import com.jakub.jpremium.proxy.api.resolver.Resolver;
import com.jakub.jpremium.proxy.api.resolver.ResolverException;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.jakub.jpremium.velocity.VelocityMessageService;
import com.velocitypowered.api.event.connection.PreLoginEvent;
import com.velocitypowered.api.event.connection.PreLoginEvent.PreLoginComponentResult;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.proxy.InboundConnection;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;
import net.kyori.adventure.text.Component;

public class VelocityPreLoginTask implements Runnable {
   private final JPremiumVelocity a;
   private final ProxyServer b;
   private final VelocityConfig c;
   private final UserRepository d;
   private final VelocityMessageService e;
   private final Resolver f;
   private final PreLoginEvent g;
   private final InboundConnection h;
   private final String i;
   private UUID j;

   public VelocityPreLoginTask(JPremiumVelocity plugin, PreLoginEvent event2) {
      this.a = plugin;
      this.b = plugin.getProxy();
      this.c = plugin.getConfig();
      this.d = plugin.getUserRepository();
      this.e = plugin.getMessageService();
      this.f = plugin.getResolver();
      this.g = event2;
      this.h = event2.getConnection();
      this.i = event2.getUsername();
   }

   @Override
   public void run() {
      try {
         this.a();
         this.b();
         this.c();
         this.d();
      } catch (LoginCompletedException ex) {
      } catch (LoginDeniedException ex2) {
         Component component = this.e.formatMessage(ex2.getMessageKey(), ex2.getNickname());
         this.g.setResult(PreLoginComponentResult.denied(component));
      } catch (Throwable ex3) {
         if (ex3.getCause() != null && ex3.getCause().getCause() instanceof SQLIntegrityConstraintViolationException) {
            Component component2 = this.e.formatMessage("preLoginErrorUniqueIdCollision", this.i);
            this.g.setResult(PreLoginComponentResult.denied(component2));
            this.a
               .getLogger()
               .warning("Could not create a user for " + this.i + " due to UUID collision with an another player! Details: " + ex3.getMessage());
            return;
         }

         Component component3 = this.e.formatMessage("preLoginErrorUserCannotBeLoaded", this.i);
         this.g.setResult(PreLoginComponentResult.denied(component3));
         ex3.printStackTrace();
      }
   }

   private void a() throws LoginDeniedException, LoginCompletedException {
      if (!CommonUtil.compileUsernamePattern(this.c.getString("allowedUsernamePattern")).matcher(this.i).matches()) {
         throw new LoginDeniedException("preLoginErrorInvalidNickname");
      }

      Player player = (Player)this.b.getPlayer(this.i).orElse(null);
      if (player != null && player.isActive()) {
         throw new LoginDeniedException("preLoginErrorAlreadyOnline");
      }
   }

   private void b() throws LoginDeniedException, LoginCompletedException {
      long value = System.currentTimeMillis();
      int num = this.c.getInt("automaticUnregisterTime");
      UserProfile user2 = this.d.findByNickname(this.i).orElse(null);
      if (user2 != null && !user2.isPremium()) {
         if (user2.isBedrock()) {
            throw new LoginDeniedException("preLoginErrorBedrockUser");
         } else {
            String str = user2.getLastNickname();
            Timestamp timestamp = CommonUtil.toTimestamp(user2.getLastSeen());
            Timestamp timestamp2 = new Timestamp(value - num * 86400000L);
            if (!this.i.equals(str)) {
               throw new LoginDeniedException("preLoginErrorInvalidNicknameCases", str);
            } else if (num > 0 && user2.isRegistered() && user2.hasLastSeen() && !timestamp2.before(timestamp)) {
               user2.setHashedPassword((String)null);
               user2.setEmailAddress((String)null);
               user2.setSessionExpires((Instant)null);
               user2.setLastAddress(null);
               user2.setLastSeen((Instant)null);
               user2.setFirstAddress(null);
               user2.setFirstSeen((Instant)null);
               this.g.setResult(PreLoginComponentResult.forceOfflineMode());
               this.d.updateUser(user2);
               this.a.fireEventAsync(new UserEvent.Unregister(user2, null));
               this.a.getUserManager().addUser(user2);
               throw new LoginCompletedException();
            } else {
               this.g.setResult(PreLoginComponentResult.forceOfflineMode());
               this.a.getUserManager().addUser(user2);
               throw new LoginCompletedException();
            }
         }
      }
   }

   private void c() throws LoginDeniedException, LoginCompletedException {
      try {
         this.j = this.f.fetchProfile(this.i).map(Profile::id).orElse(null);
      } catch (ResolverException ex) {
         this.a.getLogger().warning("Unexpected error occurred during fetching a profile: " + ex.getMessage());
         throw new LoginDeniedException("preLoginErrorServersDown");
      }

      UserProfile user2 = this.d.findByNickname(this.i).orElse(null);
      UserProfile user3 = this.j != null ? this.d.findByPremiumId(this.j).orElse(null) : null;
      if (user2 != null && user2.isPremium() && (user3 == null || !user2.getUniqueId().equals(user3.getUniqueId()))) {
         user2.setLastNickname((String)null);
         this.d.updateUser(user2);
      }

      if (user3 != null) {
         String str = user3.getLastNickname();
         if (this.i.equals(str)) {
            this.g.setResult(PreLoginComponentResult.forceOnlineMode());
            this.a.getUserManager().addUser(user3);
            throw new LoginCompletedException();
         }

         if (str != null) {
            Player player = (Player)this.a.getProxy().getPlayer(str).orElse(null);
            if (player != null && player.isActive()) {
               throw new LoginDeniedException("preLoginErrorAlreadyOnline");
            }
         }

         user3.setLastNickname(this.i);
         this.d.updateUser(user3);
         this.g.setResult(PreLoginComponentResult.forceOnlineMode());
         this.a.getUserManager().addUser(user3);
         throw new LoginCompletedException();
      }
   }

   private void d() throws LoginDeniedException, LoginCompletedException {
      boolean flag = this.c.getBoolean("registerOnWebsite");
      boolean flag2 = this.c.getBoolean("registerPremiumUsers");
      boolean flag3 = this.c.getBoolean("secondLoginCracked");
      boolean flag4 = this.c.getBoolean("detectPremiumUniqueIdsInHandshake");
      UniqueIdType uniqueIdType = this.c.getEnum(UniqueIdType.class, "uniqueIdsType");
      UUID uniqueId = uniqueIdType.equals(UniqueIdType.FIXED) ? UUID.randomUUID() : (uniqueIdType.equals(UniqueIdType.OFFLINE) ? CommonUtil.offlineUuid(this.i) : this.j);
      UUID uniqueId2 = uniqueIdType.equals(UniqueIdType.FIXED) ? UUID.randomUUID() : CommonUtil.offlineUuid(this.i);
      String str = this.h.getRemoteAddress().getAddress().getHostAddress();
      if (flag4 && this.e()) {
         this.a(uniqueId, str);
         throw new LoginCompletedException();
      }

      this.j = flag2 ? this.j : null;
      if (flag) {
         if (this.j != null) {
            this.a(uniqueId, str);
            throw new LoginCompletedException();
         } else {
            throw new LoginDeniedException("preLoginErrorRegisterAtWebsite");
         }
      } else if (this.j != null) {
         if (flag3) {
            String str2 = this.i + str;
            if (VelocityPreLoginListener.a().getIfPresent(str2) != null) {
               VelocityPreLoginListener.a().invalidate(str2);
               this.a(uniqueId2);
            } else {
               VelocityPreLoginListener.a().put(str2, VelocityPreLoginListener.a);
               this.g.setResult(PreLoginComponentResult.forceOnlineMode());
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

   private boolean e() {
      return this.g.getConnection().getProtocolVersion().noLessThan(ProtocolVersion.MINECRAFT_1_19_1)
         && this.g.getUniqueId() != null
         && this.g.getUniqueId().equals(this.j);
   }

   private void a(UUID uniqueId, String str) {
      UserProfile user2 = new UserProfile(uniqueId);
      user2.setPremiumId(this.j);
      user2.setLastNickname(this.i);
      user2.setFirstAddress(str);
      user2.setFirstSeen(Instant.now());
      this.g.setResult(PreLoginComponentResult.forceOnlineMode());
      this.d.insertUser(user2);
      this.a.getUserManager().addUser(user2);
      this.a.fireEventAsync(new UserEvent.Register(user2, null));
   }

   private void a(UUID uniqueId) {
      UserProfile user2 = new UserProfile(uniqueId);
      user2.setLastNickname(this.i);
      this.g.setResult(PreLoginComponentResult.forceOfflineMode());
      this.d.insertUser(user2);
      this.a.getUserManager().addUser(user2);
   }
}
