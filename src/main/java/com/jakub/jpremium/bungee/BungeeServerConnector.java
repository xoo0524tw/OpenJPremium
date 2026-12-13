package com.jakub.jpremium.bungee;

import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.config.ServerInfo;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;

public class BungeeServerConnector {
   private final JPremium a;
   private final ProxyServer b;
   private final BungeeConfig c;
   private final UserRepository d;
   private final BungeeMessageService e;

   public BungeeServerConnector(JPremium plugin) {
      this.a = plugin;
      this.b = plugin.getProxy();
      this.c = plugin.getConfig();
      this.d = plugin.getUserRepository();
      this.e = plugin.getMessageService();
   }

   public ServerInfo findLeastPopulatedServer(List<String> list) {
      if (list.isEmpty()) {
         return null;
      }

      ServerInfo server = null;

      while (server == null && !list.isEmpty()) {
         int num = ThreadLocalRandom.current().nextInt(list.size());
         server = this.b.getServerInfo((String)list.get(num));
         list.remove(num);
      }

      return server;
   }

   public void connectToMainServer(UserProfile user2) {
      if (Objects.nonNull(user2.getPreviousNickname())) {
         ProxiedPlayer player = this.a.getPlayer(user2);
         if (player.getServer().getInfo().getName().equals(user2.getPreviousNickname())) {
            return;
         }

         ServerInfo server = this.b.getServerInfo(user2.getPreviousNickname());
         if (Objects.nonNull(server)) {
            user2.setPreviousNickname(null);
            player.connect(server);
            return;
         }
      }

      if (user2.hasLastServer() && this.c.getBoolean("lastServerRedirection")) {
         ServerInfo server2 = this.b.getServerInfo(user2.getLastServer());
         user2.setLastServer(null);
         if (server2 != null) {
            this.e.sendMessage(user2, "lastServerRedirection");
            this.a.getPlayer(user2).connect(server2);
            return;
         }
      }

      List list = this.c.getStringList("mainServerNames");
      if (!list.isEmpty()) {
         ProxiedPlayer player2 = this.a.getPlayer(user2);
         if (player2 != null && !list.contains(player2.getServer().getInfo().getName())) {
            ServerInfo server3 = this.findLeastPopulatedServer(list);
            if (server3 != null) {
               player2.connect(server3);
            }
         }
      }
   }

   public ServerInfo resolveTargetServer(UserProfile user2, ServerInfo server) {
      List list = this.c.getStringList("limboServerNames");
      List list2 = this.c.getStringList("mainServerNames");
      if (user2.isLogged()) {
         if (user2.hasLastServer() && this.c.getBoolean("lastServerRedirection")) {
            ServerInfo server2 = this.b.getServerInfo(user2.getLastServer());
            user2.setLastServer(null);
            this.a.runAsync(() -> this.d.updateUser(user2));
            if (server2 != null) {
               user2.setInitialServerConnected(true);
               return server2;
            }
         }

         if (list2.isEmpty()) {
            return null;
         } else {
            return this.b(user2, server) ? server : this.findLeastPopulatedServer(list2);
         }
      } else {
         if (list.isEmpty()) {
            return null;
         }

         if (this.b(user2, server)) {
            user2.setPreviousNickname(server.getName());
         }

         return this.findLeastPopulatedServer(list);
      }
   }

   private boolean b(UserProfile user2, ServerInfo server) {
      PendingConnection connection2 = this.a.getPlayer(user2).getPendingConnection();
      InetSocketAddress inetSocketAddress = connection2.getVirtualHost();
      if (inetSocketAddress == null) {
         return false;
      }

      String str = (String)connection2.getListener().getForcedHosts().get(inetSocketAddress.getHostString());
      return str != null && str.equals(server.getName());
   }

   public void sendBackendState(UserProfile user2, Server server) {
      ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
      DataOutputStream dataStream = new DataOutputStream(byteStream);
      ProxiedPlayer player = this.a.getPlayer(user2);
      if (player == null) {
         this.a.getLogger().warning("Could not send data to a back-end server for player %s due to missing player!".formatted(user2.getLastNickname()));
      } else {
         String str = user2.getAuthState().name();
         String str2 = user2.getCaptchaCode();
         String str3 = this.c.getString("accessToken");
         String str4 = CommonUtil.GSON.toJson(user2);

         try {
            dataStream.writeUTF(Objects.requireNonNull(str3, "accessToken"));
            dataStream.writeUTF(Objects.requireNonNull(str, "state"));
            dataStream.writeUTF(Objects.requireNonNull(str2, "captchaCode"));
            dataStream.writeUTF(Objects.requireNonNull(str4, "extraData"));
            server.sendData("jpremium:state", byteStream.toByteArray());
         } catch (Throwable ex) {
            player.disconnect(TextComponent.fromLegacy("Could not send data to a Spigot server!"));
            ex.printStackTrace();
         }
      }
   }
}
