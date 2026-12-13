package com.jakub.jpremium.backend;

import com.google.gson.JsonObject;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class BackendUserManager {
   private final Map<UUID, BackendUserManager.Session> sessions = new ConcurrentHashMap<>();

   public Optional<BackendUserManager.Session> getSession(UUID uniqueId2) {
      return Optional.ofNullable(this.sessions.get(uniqueId2));
   }

   public void addSession(BackendUserManager.Session session) {
      this.sessions.put(session.getUniqueId(), session);
   }

   public void removeSession(BackendUserManager.Session session) {
      this.sessions.remove(session.getUniqueId());
   }

   public static class Session {
      private final UUID uniqueId;
      private UserProfile.AuthState authState;
      private String captchaCode;
      private JsonObject profileJson;
      private boolean captchaRendered;

      public UUID getUniqueId() {
         return this.uniqueId;
      }

      public UserProfile.AuthState getAuthState() {
         return this.authState;
      }

      public void setAuthState(UserProfile.AuthState state) {
         this.authState = state;
      }

      public String getCaptchaCode() {
         return this.captchaCode;
      }

      public void setCaptchaCode(String state) {
         this.captchaCode = state;
      }

      public JsonObject getProfileJson() {
         return this.profileJson;
      }

      public void setProfileJson(String state) {
         this.profileJson = (JsonObject)CommonUtil.GSON.fromJson(state, JsonObject.class);
      }

      public boolean isCaptchaRendered() {
         return this.captchaRendered;
      }

      public void setCaptchaRendered(boolean state) {
         this.captchaRendered = state;
      }

      public boolean hasCaptchaCode() {
         return this.captchaCode != null;
      }

      public boolean hasProfileJson() {
         return this.profileJson != null;
      }

      private Session(UUID state) {
         this.uniqueId = state;
         this.authState = UserProfile.AuthState.UNKNOWN;
      }

      public static BackendUserManager.Session of(Player player) {
         return new BackendUserManager.Session(player.getUniqueId());
      }

      public Player getPlayer() {
         return Bukkit.getPlayer(this.uniqueId);
      }
   }
}
