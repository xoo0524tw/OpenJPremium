package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.BungeeMessageService;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import java.util.List;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;
import net.md_5.bungee.api.event.PlayerDisconnectEvent;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeDisconnectListener implements Listener {
   private final JPremium a;
   private final UserManager b;
   private final BungeeConfig c;
   private final UserRepository d;
   private final BungeeMessageService e;

   public BungeeDisconnectListener(JPremium plugin2) {
      this.a = plugin2;
      this.b = plugin2.getUserManager();
      this.c = plugin2.getConfig();
      this.d = plugin2.getUserRepository();
      this.e = plugin2.getMessageService();
   }

   @EventHandler
   public void a(PlayerDisconnectEvent event2) {
      ProxiedPlayer player = event2.getPlayer();
      UserProfile user2 = this.b.getByUniqueId(player.getUniqueId()).orElse(null);
      if (user2 != null) {
         this.b.removeUser(user2);
         if (!user2.isLogged()) {
            user2.setAuthDeadlineMillis(0L);
            user2.setPreviousNickname(null);
         }

         user2.setLogged(false);
         user2.setPendingVerificationToken(null);
         user2.clearConfirmableCommand();
         boolean flag = this.c.getBoolean("lastServerRedirection");
         if (flag) {
            List list = this.c.getStringList("limboServerNames");
            List list2 = this.c.getStringList("mainServerNames");
            Server server = player.getServer();
            if (server != null) {
               ServerInfo server2 = server.getInfo();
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
