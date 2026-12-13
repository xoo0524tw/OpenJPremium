package com.jakub.jpremium.velocity;

import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;

public class VelocityServerConnector {
   private final JPremiumVelocity a;
   private final ProxyServer b;
   private final VelocityConfig c;
   private final UserRepository d;
   private final VelocityMessageService e;

   public VelocityServerConnector(JPremiumVelocity plugin) {
      this.b = plugin.getProxy();
      this.c = plugin.getConfig();
      this.d = plugin.getUserRepository();
      this.e = plugin.getMessageService();
      this.a = plugin;
   }

   public RegisteredServer findLeastPopulatedServer(List<String> list) {
      if (list.isEmpty()) {
         return null;
      }

      RegisteredServer server2 = null;

      while (server2 == null && !list.isEmpty()) {
         int num = ThreadLocalRandom.current().nextInt(list.size());
         server2 = (RegisteredServer)this.b.getServer((String)list.get(num)).orElse(null);
         list.remove(num);
      }

      return server2;
   }

   public void connectToMainServer(UserProfile user2) {
      if (user2.hasLastServer() && this.c.getBoolean("lastServerRedirection")) {
         RegisteredServer server2 = (RegisteredServer)this.b.getServer(user2.getLastServer()).orElse(null);
         user2.setLastServer(null);
         if (server2 != null) {
            user2.setInitialServerConnected(true);
            this.a.getPlayer(user2).createConnectionRequest(server2).fireAndForget();
            return;
         }
      }

      List list = this.c.getStringList("mainServerNames");
      if (!list.isEmpty()) {
         Player player = this.a.getPlayer(user2);
         if (player != null && !list.contains(((ServerConnection)this.a.getPlayer(user2).getCurrentServer().orElse(null)).getServerInfo().getName())) {
            RegisteredServer server3 = this.findLeastPopulatedServer(list);
            if (server3 != null) {
               this.a.getPlayer(user2).createConnectionRequest(server3).fireAndForget();
            }
         }
      }
   }

   public RegisteredServer resolveInitialServer(UserProfile user2) {
      List list = this.c.getStringList("limboServerNames");
      List list2 = this.c.getStringList("mainServerNames");
      if (user2.isLogged()) {
         if (user2.hasLastServer() && this.c.getBoolean("lastServerRedirection")) {
            RegisteredServer server2 = (RegisteredServer)this.b.getServer(user2.getLastServer()).orElse(null);
            user2.setLastServer(null);
            this.a.runAsync(() -> this.d.updateUser(user2));
            if (server2 != null) {
               user2.setInitialServerConnected(true);
               return server2;
            }
         }

         return list2.isEmpty() ? null : this.findLeastPopulatedServer(list2);
      } else {
         return list.isEmpty() ? null : this.findLeastPopulatedServer(list);
      }
   }

   public void sendBackendState(UserProfile user2, Player player) {
      ServerConnection serverConnection = (ServerConnection)player.getCurrentServer().orElse(null);
      if (Objects.isNull(serverConnection)) {
         this.a
            .getLogger()
            .warning(
               "Could not send data to a back-end server for player %s because the player isn't connected to any server!".formatted(user2.getLastNickname())
            );
      } else {
         ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
         DataOutputStream dataStream = new DataOutputStream(byteStream);
         String str = user2.getAuthState().name();
         String str2 = user2.getCaptchaCode();
         String str3 = this.c.getString("accessToken");
         String str4 = CommonUtil.GSON.toJson(user2);

         try {
            dataStream.writeUTF(Objects.requireNonNull(str3, "accessToken"));
            dataStream.writeUTF(Objects.requireNonNull(str, "state"));
            dataStream.writeUTF(Objects.requireNonNull(str2, "captchaCode"));
            dataStream.writeUTF(Objects.requireNonNull(str4, "extraData"));
            serverConnection.sendPluginMessage(JPremiumVelocity.STATE_CHANNEL, byteStream.toByteArray());
         } catch (Throwable ex) {
            player.disconnect(Component.text("Could not send data to a Spigot server!"));
            ex.printStackTrace();
         }
      }
   }
}
