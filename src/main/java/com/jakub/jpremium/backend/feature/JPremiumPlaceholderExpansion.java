package com.jakub.jpremium.backend.feature;

import com.jakub.jpremium.backend.BackendUserManager;

import com.google.gson.JsonElement;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.Plugin;

public class JPremiumPlaceholderExpansion extends PlaceholderExpansion {
   private static final DateTimeFormatter a = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());
   private final Plugin b;
   private final BackendUserManager c;

   public JPremiumPlaceholderExpansion(Plugin plugin2, BackendUserManager userManager) {
      this.b = plugin2;
      this.c = userManager;
   }

   public String getIdentifier() {
      return "JPremium";
   }

   public String getAuthor() {
      return "Jakubson";
   }

   public String getVersion() {
      return this.b.getDescription().getVersion();
   }

   public String onRequest(OfflinePlayer player, String str) {
      if (Objects.isNull(player)) {
         return null;
      } else {
         UUID uniqueId = player.getUniqueId();
         BackendUserManager.Session session = this.c.getSession(uniqueId).orElse(null);
         if (Objects.isNull(session)) {
            return null;
         } else if (str.startsWith("state")) {
            return session.getAuthState().name();
         } else if (str.startsWith("captcha_code")) {
            return session.getCaptchaCode();
         } else if (str.startsWith("unique_id")) {
            return this.a(session, "uniqueId");
         } else if (str.startsWith("premium_id")) {
            return this.a(session, "premiumId");
         } else if (str.startsWith("last_nickname")) {
            return this.a(session, "lastNickname");
         } else if (str.startsWith("hashed_password")) {
            return this.a(session, "hashedPassword");
         } else if (str.startsWith("verification_token")) {
            return this.a(session, "verificationToken");
         } else if (str.startsWith("email_address")) {
            return this.a(session, "emailAddress");
         } else if (str.startsWith("session_expires")) {
            return this.b(session, "sessionExpires");
         } else if (str.startsWith("last_server")) {
            return this.a(session, "lastServer");
         } else if (str.startsWith("last_address")) {
            return this.a(session, "lastAddress");
         } else if (str.startsWith("last_seen")) {
            return this.b(session, "lastSeen");
         } else if (str.startsWith("first_address")) {
            return this.a(session, "firstAddress");
         } else {
            return str.startsWith("first_seen") ? this.b(session, "firstSeen") : null;
         }
      }
   }

   private String a(BackendUserManager.Session session, String str) {
      return this.a(session, str, JsonElement::getAsString);
   }

   private String b(BackendUserManager.Session session, String str) {
      return this.a(session, str, val -> a.format(Instant.ofEpochSecond(val.getAsLong())));
   }

   private String a(BackendUserManager.Session session, String str, Function<JsonElement, String> mapper) {
      return session.hasProfileJson() && session.getProfileJson().has(str) ? (String)mapper.apply(session.getProfileJson().get(str)) : "<null>";
   }
}
