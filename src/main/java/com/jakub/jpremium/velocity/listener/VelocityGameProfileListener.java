package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.common.util.UniqueIdType;
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.player.GameProfileRequestEvent;
import java.time.Instant;
import java.util.UUID;

public class VelocityGameProfileListener {
   private final JPremiumVelocity a;
   private final VelocityConfig b;
   private final UserRepository c;

   public VelocityGameProfileListener(JPremiumVelocity plugin) {
      this.a = plugin;
      this.b = plugin.getConfig();
      this.c = plugin.getUserRepository();
   }

   @Subscribe
   public void a(GameProfileRequestEvent event2) {
      boolean flag = this.b.getBoolean("floodgateSupport");
      if (!flag || event2.getGameProfile().getId().getMostSignificantBits() != 0L) {
         String str = event2.getUsername();
         String str2 = event2.getConnection().getRemoteAddress().getAddress().getHostAddress();
         String str3 = str + str2;
         if (VelocityPreLoginListener.a().getIfPresent(str3) != null) {
            VelocityPreLoginListener.a().invalidate(str3);
            UniqueIdType uniqueIdType = this.b.getEnum(UniqueIdType.class, "uniqueIdsType");
            UUID uniqueId = uniqueIdType.equals(UniqueIdType.FIXED)
               ? UUID.randomUUID()
               : (uniqueIdType.equals(UniqueIdType.OFFLINE) ? CommonUtil.offlineUuid(str) : event2.getOriginalProfile().getId());
            UserProfile user2 = new UserProfile(uniqueId);
            user2.setPremiumId(event2.getOriginalProfile().getId());
            user2.setLastNickname(str);
            user2.setFirstAddress(str2);
            user2.setFirstSeen(Instant.now());
            event2.setGameProfile(event2.getGameProfile().withId(user2.getUniqueId()));
            this.a.runAsync(() -> this.c.insertUser(user2));
            this.a.getUserManager().addUser(user2);
            this.a.fireEventAsync(new UserEvent.Register(user2, null));
         }

         UserProfile user3 = this.a.getUserManager().getByNickname(event2.getUsername()).orElse(null);
         if (user3 != null) {
            event2.setGameProfile(event2.getGameProfile().withId(user3.getUniqueId()));
         }
      }
   }
}
