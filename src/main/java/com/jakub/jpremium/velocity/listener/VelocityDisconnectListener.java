package com.jakub.jpremium.velocity.listener;

import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.velocity.JPremiumVelocity;
import com.jakub.jpremium.velocity.VelocityConfig;
import com.jakub.jpremium.velocity.VelocityMessageService;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.ServerInfo;
import java.util.List;

public class VelocityDisconnectListener {
   private final JPremiumVelocity a;
   private final UserManager b;
   private final VelocityConfig c;
   private final UserRepository d;
   private final VelocityMessageService e;

   public VelocityDisconnectListener(JPremiumVelocity plugin) {
      this.a = plugin;
      this.b = plugin.getUserManager();
      this.c = plugin.getConfig();
      this.d = plugin.getUserRepository();
      this.e = plugin.getMessageService();
   }

   @Subscribe
   public void a(DisconnectEvent event2) {
      Player player = event2.getPlayer();
      UserProfile user2 = this.b.getByUniqueId(player.getUniqueId()).orElse(null);
      if (user2 != null) {
         this.b.removeUser(user2);
         if (!user2.isLogged()) {
            user2.setAuthDeadlineMillis(0L);
            user2.setPreviousNickname(null);
            this.e.clearBossBar(user2);
         }

         user2.setLogged(false);
         user2.setPendingVerificationToken(null);
         user2.clearConfirmableCommand();
         boolean flag = this.c.getBoolean("lastServerRedirection");
         if (flag) {
            List list = this.c.getStringList("limboServerNames");
            List list2 = this.c.getStringList("mainServerNames");
            ServerConnection serverConnection = (ServerConnection)player.getCurrentServer().orElse(null);
            if (serverConnection != null) {
               ServerInfo server2 = serverConnection.getServerInfo();
               String str = server2.getName();
               if (!list2.contains(str) && !list.contains(str)) {
                  user2.setLastServer(str);
                  this.a.runAsync(() -> this.d.updateUser(user2));
               }
            }
         }
      }
   }
}
