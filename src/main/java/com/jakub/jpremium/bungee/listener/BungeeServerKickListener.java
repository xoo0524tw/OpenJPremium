package com.jakub.jpremium.bungee.listener;

import com.jakub.jpremium.bungee.BungeeConfig;
import com.jakub.jpremium.bungee.BungeeMessageService;
import com.jakub.jpremium.bungee.BungeeServerConnector;
import com.jakub.jpremium.bungee.JPremium;
import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import java.util.List;
import java.util.Objects;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.event.ServerKickEvent;
import net.md_5.bungee.api.event.ServerKickEvent.State;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.event.EventHandler;

public class BungeeServerKickListener implements Listener {
   private final BungeeConfig a;
   private final UserManager b;
   private final BungeeMessageService c;
   private final BungeeServerConnector d;

   public BungeeServerKickListener(JPremium plugin2) {
      this.a = plugin2.getConfig();
      this.b = plugin2.getUserManager();
      this.c = plugin2.getMessageService();
      this.d = plugin2.getServerConnector();
   }

   @EventHandler
   public void a(ServerKickEvent event2) {
      boolean flag = this.a.getBoolean("disconnectRedirection");
      if (flag) {
         ProxiedPlayer player = event2.getPlayer();
         UserProfile user2 = this.b.getByUniqueId(player.getUniqueId()).orElse(null);
         if (!Objects.isNull(user2)) {
            State state = event2.getState();
            BaseComponent[] array = event2.getKickReasonComponent();
            ServerInfo server = event2.getKickedFrom();
            String str = server.getName();
            if (player.isConnected() && state.equals(State.CONNECTED)) {
               List list = this.a.getStringList("limboServerNames");
               List list2 = this.a.getStringList("mainServerNames");
               list.remove(str);
               list2.remove(str);
               ServerInfo server2 = this.d.findLeastPopulatedServer(user2.isLogged() ? list2 : list);
               if (server2 != null) {
                  event2.setCancelServer(server2);
                  event2.setCancelled(true);
                  this.c.sendTitleAndChat(user2, "disconnectRedirection", "%reason%", TextComponent.toLegacyText(array));
               }
            }
         }
      }
   }
}
