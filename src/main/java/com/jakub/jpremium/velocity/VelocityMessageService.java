package com.jakub.jpremium.velocity;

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
import com.jakub.jpremium.proxy.api.event.velocity.UserEvent;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.network.ProtocolVersion;
import com.velocitypowered.api.proxy.Player;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.bossbar.BossBar.Color;
import net.kyori.adventure.bossbar.BossBar.Overlay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import net.kyori.adventure.title.Title.Times;
import net.kyori.adventure.util.Ticks;

public class VelocityMessageService {
   private final JPremiumVelocity a;
   private final VelocityConfig b;
   private final VelocityConfig c;
   private final Map<UUID, BossBar> d = new ConcurrentHashMap<>();
   private static final Provider e = new Provider(Type.TRANSPORT, "smtp", "com.jakub.jpremium.library.com.sun.mail.smtp.SMTPTransport", "Oracle", "2.0.1");

   public VelocityMessageService(JPremiumVelocity plugin) {
      this.a = plugin;
      this.b = plugin.getConfig();
      this.c = plugin.getMessagesConfig();
      plugin.scheduleRepeating(this::a, 1L, TimeUnit.SECONDS);
   }

   public Component formatMessage(String str, String str2, String... args) {
      String str3 = this.c.getString(str);
      if (str3 == null) {
         return Component.text("<undefined path: " + str + ">");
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

      return (Component)(str3.startsWith("<") ? MiniMessage.miniMessage().deserialize(str3) : LegacyComponentSerializer.legacyAmpersand().deserialize(str3));
   }

   public void sendMessage(CommandSource sender, String str) {
      if (sender != null) {
         Component component = this.formatMessage(str, "");
         if (component != null) {
            sender.sendMessage(component);
         }
      }
   }

   public void sendMessage(CommandSource sender, String str, String str2, String... args) {
      if (Objects.nonNull(sender)) {
         Component component = this.formatMessage(str2, str, args);
         if (component != null) {
            sender.sendMessage(component);
         }
      }
   }

   public void sendMessage(CommandSource sender, UserProfile user2, String str, String... args) {
      if (Objects.nonNull(sender)) {
         String str2 = user2.getLastNickname();
         Component component = this.formatMessage(str, str2, args);
         if (component != null) {
            sender.sendMessage(component);
         }
      }
   }

   public void sendMessage(UserProfile user2, String str, String... args) {
      Player player = this.a.getPlayer(user2);
      if (Objects.nonNull(player)) {
         String str2 = player.getUsername();
         Component component = this.formatMessage(str, str2, args);
         if (component != null) {
            player.sendMessage(component);
         }
      }
   }

   public void disconnect(UserProfile user2, String str, String... args) {
      Player player = this.a.getPlayer(user2);
      if (Objects.nonNull(player)) {
         String str2 = player.getUsername();
         Component component = this.formatMessage(str, str2, args);
         player.disconnect(component);
      }
   }

   public void sendActionBar(UserProfile user2, String str, String... args) {
      Player player = this.a.getPlayer(user2);
      if (Objects.nonNull(player)) {
         String str2 = player.getUsername();
         ProtocolVersion protocolVersion = player.getProtocolVersion();
         Component component = this.formatMessage(str, str2, args);
         if (component != null && protocolVersion.getProtocol() >= 47) {
            player.sendActionBar(component);
         }
      }
   }

   public void clearActionBar(UserProfile user2) {
      Player player = this.a.getPlayer(user2);
      if (Objects.nonNull(player)) {
         ProtocolVersion protocolVersion = player.getProtocolVersion();
         if (protocolVersion.getProtocol() >= 47) {
            player.sendActionBar(Component.empty());
         }
      }
   }

   public void sendTitleAndChat(UserProfile user2, String str, String... args) {
      Player player = this.a.getPlayer(user2);
      if (!Objects.isNull(player)) {
         ProtocolVersion protocolVersion = player.getProtocolVersion();
         String str2 = player.getUsername();
         Component component = this.formatMessage(str.concat("Title"), str2, args);
         Component component2 = this.formatMessage(str.concat("SubTitle"), str2, args);
         Component component3 = this.formatMessage(str.concat("Chat"), str2, args);
         int num = this.c.getInt(str.concat("FadeIn"));
         int num2 = this.c.getInt(str.concat("Stay"));
         int num3 = this.c.getInt(str.concat("FadeOut"));
         int num4 = protocolVersion.getProtocol();
         if (component != null && component2 != null && num4 >= 47) {
            player.showTitle(Title.title(component, component2, Times.times(Ticks.duration(num), Ticks.duration(num2), Ticks.duration(num3))));
         }

         if (component3 != null) {
            player.sendMessage(component3);
         }
      }
   }

   public void sendBossBar(UserProfile user2, String str, float ratio, String... args) {
      Player player = this.a.getPlayer(user2);
      if (!Objects.isNull(player)) {
         String str2 = player.getUsername();
         ProtocolVersion protocolVersion = player.getProtocolVersion();
         Component component = this.formatMessage(str.concat("Title"), str2, args);
         String str3 = this.c.getString(str.concat("Color")).toLowerCase(Locale.ROOT);
         String str4 = this.c.getString(str.concat("Division")).toLowerCase(Locale.ROOT);
         int num = protocolVersion.getProtocol();
         if (component != null && num >= 107) {
            if (this.d.containsKey(user2.getUniqueId())) {
               BossBar bossBar2 = this.d.get(user2.getUniqueId());
               bossBar2.progress(ratio);
               bossBar2.name(component);
            } else {
               BossBar bossBar3 = BossBar.bossBar(
                  component, ratio, (Color)Color.NAMES.valueOr(str3, Color.YELLOW), (Overlay)Overlay.NAMES.valueOr(str4, Overlay.NOTCHED_6)
               );
               player.showBossBar(bossBar3);
               this.d.put(user2.getUniqueId(), bossBar3);
            }
         }
      }
   }

   public void clearBossBar(UserProfile user2) {
      Player player = this.a.getPlayer(user2);
      BossBar bossBar2 = this.d.remove(user2.getUniqueId());
      if (!Objects.isNull(player)) {
         ProtocolVersion protocolVersion = player.getProtocolVersion();
         int num = protocolVersion.getProtocol();
         if (num >= 107 && bossBar2 != null) {
            player.hideBossBar(bossBar2);
         }
      }
   }

   public void sendEmail(UserProfile user2, String str, String str2, Map<String, String> map) {
      if (user2.hasEmailAddress()) {
         String str3 = this.b.getString("mailUser");
         String str4 = this.b.getString("mailPassword");
         String str5 = this.b.getString("mailHost");
         String str6 = this.b.getString("mailName");
         int num = this.b.getInt("mailPort");
         boolean flag = this.b.getBoolean("mailUseTLS");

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
      float ratio = this.b.getInt("maximumAuthorisationTime") * 1000;

      for (UserProfile user2 : this.a.getUserManager().getAllUsers()) {
         if (!user2.isLogged()) {
            long value = user2.getAuthDeadlineMillis();
            if (value > 0L) {
               long value2 = value - System.currentTimeMillis();
               float ratio2 = (float)value2 / ratio;
               long value3 = value2 / 1000L;
               String str = user2.isRegistered() ? "loginErrorTimeElapsed" : "registerErrorTimeElapsed";
               String str2 = user2.isRegistered() ? "loginBossBarTimer" : "registerBossBarTimer";
               String str3 = user2.isRegistered() ? "loginActionBarTimer" : "registerActionBarTimer";
               String[] args = new String[]{"%time%", String.valueOf(value3), "%captcha_code%", user2.getCaptchaCode()};
               if (value2 <= 0L) {
                  this.a.fireEventAsync(new UserEvent.FailedLogin(user2, null, UserEvent.FailedLogin.Reason.TIMEOUT));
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
