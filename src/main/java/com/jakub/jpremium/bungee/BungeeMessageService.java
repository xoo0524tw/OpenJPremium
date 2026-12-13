package com.jakub.jpremium.bungee;

import com.jakub.jpremium.common.user.UserProfile;
import jakarta.activation.CommandMap;
import jakarta.activation.MailcapCommandMap;
import jakarta.mail.Provider;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.Message.RecipientType;
import jakarta.mail.Provider.Type;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import com.jakub.jpremium.proxy.api.event.bungee.UserEvent;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.connection.PendingConnection;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.protocol.Protocol;
import net.md_5.bungee.protocol.packet.BossBar;

public class BungeeMessageService {
   private final JPremium a;
   private final ProxyServer b;
   private final BungeeConfig c;
   private final BungeeConfig d;
   private static final Provider e = new Provider(Type.TRANSPORT, "smtp", "com.jakub.jpremium.library.com.sun.mail.smtp.SMTPTransport", "Oracle", "2.0.1");

   public BungeeMessageService(JPremium plugin) {
      this.a = plugin;
      this.b = plugin.getProxy();
      this.c = plugin.getConfig();
      this.d = plugin.getMessagesConfig();
      plugin.scheduleRepeating(this::a, 1L, TimeUnit.SECONDS);
   }

   public BaseComponent formatMessage(String str, String str2, String... args) {
      String str3 = this.d.getString(str);
      if (str3 == null) {
         return TextComponent.fromLegacy("<undefined path: " + str + ">");
      }

      if (str3.isEmpty()) {
         return null;
      }

      for (int i = 0; i < args.length; i += 2) {
         str3 = str3.replace(args[i], args[i + 1]);
      }

      if (str2 != null) {
         str3 = str3.replace("%nickname%", str2);
      }

      str3 = ChatColor.translateAlternateColorCodes('&', str3);
      return TextComponent.fromLegacy(str3);
   }

   public void sendMessage(CommandSender sender, String str) {
      if (sender != null) {
         BaseComponent component = this.formatMessage(str, "");
         if (component != null) {
            sender.sendMessage(component);
         }
      }
   }

   public void sendMessage(CommandSender sender, String str, String str2, String... args) {
      if (Objects.nonNull(sender)) {
         BaseComponent component = this.formatMessage(str2, str, args);
         if (component != null) {
            sender.sendMessage(component);
         }
      }
   }

   public void sendMessage(CommandSender sender, UserProfile user2, String str, String... args) {
      if (Objects.nonNull(sender)) {
         String str2 = user2.getLastNickname();
         BaseComponent component = this.formatMessage(str, str2, args);
         if (component != null) {
            sender.sendMessage(component);
         }
      }
   }

   public void sendMessage(UserProfile user2, String str, String... args) {
      ProxiedPlayer player = this.a.getPlayer(user2);
      if (Objects.nonNull(player)) {
         String str2 = player.getName();
         BaseComponent component = this.formatMessage(str, str2, args);
         if (component != null) {
            player.sendMessage(component);
         }
      }
   }

   public void disconnect(UserProfile user2, String str, String... args) {
      ProxiedPlayer player = this.a.getPlayer(user2);
      if (Objects.nonNull(player)) {
         String str2 = player.getName();
         BaseComponent component = this.formatMessage(str, str2, args);
         player.disconnect(component);
      }
   }

   public void sendActionBar(UserProfile user2, String str, String... args) {
      ProxiedPlayer player = this.a.getPlayer(user2);
      if (Objects.nonNull(player)) {
         String str2 = player.getName();
         PendingConnection connection2 = player.getPendingConnection();
         BaseComponent component = this.formatMessage(str, str2, args);
         if (component != null && connection2.getVersion() >= 47) {
            player.sendMessage(ChatMessageType.ACTION_BAR, component);
         }
      }
   }

   public void clearActionBar(UserProfile user2) {
      ProxiedPlayer player = this.a.getPlayer(user2);
      if (Objects.nonNull(player)) {
         PendingConnection connection2 = player.getPendingConnection();
         if (connection2.getVersion() >= 47) {
            player.sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(""));
         }
      }
   }

   public void sendTitleAndChat(UserProfile user2, String str, String... args) {
      ProxiedPlayer player = this.a.getPlayer(user2);
      if (!Objects.isNull(player)) {
         PendingConnection connection2 = player.getPendingConnection();
         String str2 = player.getName();
         BaseComponent component = this.formatMessage(str.concat("Title"), str2, args);
         BaseComponent component2 = this.formatMessage(str.concat("SubTitle"), str2, args);
         BaseComponent component3 = this.formatMessage(str.concat("Chat"), str2, args);
         int num = this.d.getInt(str.concat("FadeIn"));
         int num2 = this.d.getInt(str.concat("Stay"));
         int num3 = this.d.getInt(str.concat("FadeOut"));
         int num4 = connection2.getVersion();
         if (component != null && component2 != null && num4 >= 47) {
            this.b.createTitle().title(component).subTitle(component2).fadeIn(num).stay(num2).fadeOut(num3).send(player);
         }

         if (component3 != null) {
            player.sendMessage(component3);
         }
      }
   }

   public void sendBossBar(UserProfile user2, String str, float ratio, String... args) {
      ProxiedPlayer player = this.a.getPlayer(user2);
      if (!Objects.isNull(player)) {
         String str2 = player.getName();
         PendingConnection connection2 = player.getPendingConnection();
         BaseComponent component = this.formatMessage(str.concat("Title"), str2, args);
         BossBar bossBar = new BossBar(user2.getUniqueId(), 0);
         int num = this.a(this.d.getString(str.concat("Color")));
         int num2 = this.b(this.d.getString(str.concat("Division")));
         int num3 = connection2.getVersion();
         if (component != null && num3 >= 107) {
            bossBar.setColor(num);
            bossBar.setDivision(num2);
            bossBar.setHealth(ratio);
            bossBar.setFlags((byte)2);
            bossBar.setTitle(component);
            player.unsafe().sendPacket(bossBar);
         }
      }
   }

   private int a(String str) {
      if (str == null) {
         return 4;
      }

      return switch (str.toUpperCase(Locale.ROOT)) {
         case "PINK" -> 0;
         case "BLUE" -> 1;
         case "RED" -> 2;
         case "GREEN" -> 3;
         case "YELLOW" -> 4;
         case "PURPLE" -> 5;
         case "WHITE" -> 6;
         default -> 4;
      };
   }

   private int b(String str) {
      if (str == null) {
         return 1;
      }

      return switch (str.toUpperCase(Locale.ROOT)) {
         case "PROGRESS" -> 0;
         case "NOTCHED_6" -> 1;
         case "NOTCHED_10" -> 2;
         case "NOTCHED_12" -> 3;
         case "NOTCHED_20" -> 4;
         default -> 1;
      };
   }

   public void clearBossBar(UserProfile user2) {
      ProxiedPlayer player = this.a.getPlayer(user2);
      if (!Objects.isNull(player)) {
         PendingConnection connection2 = player.getPendingConnection();
         BossBar bossBar = new BossBar(user2.getUniqueId(), 1);
         int num = connection2.getVersion();
         if (num >= 107) {
            player.unsafe().sendPacket(bossBar);
         }
      }
   }

   public void sendEmail(UserProfile user2, String str, String str2, Map<String, String> map) {
      if (user2.hasEmailAddress()) {
         String str3 = this.c.getString("mailUser");
         String str4 = this.c.getString("mailPassword");
         String str5 = this.c.getString("mailHost");
         String str6 = this.c.getString("mailName");
         int num = this.c.getInt("mailPort");
         boolean flag = this.c.getBoolean("mailUseTLS");

         for (Entry entry : map.entrySet()) {
            str2 = str2.replace((CharSequence)entry.getKey(), (CharSequence)entry.getValue());
         }

         Properties properties = new Properties();
         properties.setProperty("mail.smtp.host", str5);
         properties.setProperty("mail.smtp.port", String.valueOf(num));
         if (!str4.isEmpty()) {
            properties.setProperty("mail.smtp.auth", "true");
         }

         if (num == 465) {
            properties.setProperty("mail.smtp.ssl.enable", "true");
         } else {
            properties.setProperty("mail.smtp.starttls.enable", String.valueOf(flag));
         }

         try {
            Session session = Session.getInstance(properties, null);
            session.setProvider(e);
            MimeMessage message = new MimeMessage(session);
            InternetAddress address = new InternetAddress(str3, str6);
            InternetAddress address2 = new InternetAddress(user2.getEmailAddress());
            Thread.currentThread().setContextClassLoader(this.getClass().getClassLoader());
            ((MailcapCommandMap)CommandMap.getDefaultCommandMap()).addMailcap("text/html;; x-java-content-handler=com.sun.mail.handlers.text_html");
            message.setFrom(address);
            message.addRecipient(RecipientType.TO, address2);
            message.setSubject(str, "UTF-8");
            message.setContent(str2, "text/html; charset=UTF-8");
            if (str4.isEmpty()) {
               Transport.send(message);
            } else {
               Transport.send(message, str3, str4);
            }
         } catch (Exception ex) {
            ex.printStackTrace();
         }
      }
   }

   private void a() {
      float ratio = this.c.getInt("maximumAuthorisationTime") * 1000;

      for (UserProfile user2 : this.a.getUserManager().getAllUsers()) {
         if (!user2.isLogged()) {
            long value = user2.getAuthDeadlineMillis();
            if (value > 0L) {
               long value2 = value - System.currentTimeMillis();
               float ratio2 = (float)value2 / ratio;
               long value3 = value2 / 1000L;
               if (this.a.getPlayer(user2) instanceof UserConnection userConnection) {
                  Protocol protocol2 = userConnection.getCh().getDecodeProtocol();
                  if (Objects.equals(protocol2, Protocol.GAME)) {
                     String str = user2.isRegistered() ? "loginErrorTimeElapsed" : "registerErrorTimeElapsed";
                     String str2 = user2.isRegistered() ? "loginBossBarTimer" : "registerBossBarTimer";
                     String str3 = user2.isRegistered() ? "loginActionBarTimer" : "registerActionBarTimer";
                     String[] args = new String[]{"%time%", String.valueOf(value3), "%captcha_code%", user2.getCaptchaCode()};
                     if (value2 <= 0L) {
                        this.a.callEventAsync(new UserEvent.FailedLogin(user2, null, UserEvent.FailedLogin.Reason.TIMEOUT));
                        this.disconnect(user2, str);
                     } else {
                        this.sendBossBar(user2, str2, ratio2, args);
                        this.sendActionBar(user2, str3, args);
                     }
                  }
               }
            }
         }
      }
   }
}
