package com.jakub.jpremium.common.user;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;
import com.jakub.jpremium.common.util.SecurityCache;
import com.jakub.jpremium.proxy.api.user.User;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class UserProfile implements User {
   @Expose
   @SerializedName("uniqueId")
   private UUID uniqueId;
   @Expose
   @SerializedName("premiumId")
   private UUID premiumId;
   @Expose
   @SerializedName("lastNickname")
   private String lastNickname;
   @Expose
   @SerializedName("emailAddress")
   private String emailAddress;
   @Expose
   @SerializedName("hashedPassword")
   private String hashedPassword;
   @Expose
   @SerializedName("verificationToken")
   private String verificationToken;
   @Expose
   @SerializedName("sessionExpires")
   private Instant sessionExpires;
   @Expose
   @SerializedName("lastServer")
   private String lastServer;
   @Expose
   @SerializedName("lastSeen")
   private Instant lastSeen;
   @Expose
   @SerializedName("lastAddress")
   private String lastAddress;
   @Expose
   @SerializedName("firstSeen")
   private Instant firstSeen;
   @Expose
   @SerializedName("firstAddress")
   private String firstAddress;
   private long authDeadlineMillis;
   private boolean logged;
   private boolean initialServerConnected;
   private String captchaCode;
   private String pendingVerificationToken;
   private Runnable confirmableCommand;
   private long confirmationExpiresAt;
   private String previousNickname;

   @Override
   public UUID getUniqueId() {
      return this.uniqueId;
   }

   public void setUniqueId(UUID uniqueId2) {
      this.uniqueId = uniqueId2;
   }

   @Override
   public UUID getPremiumId() {
      return this.premiumId;
   }

   public void setPremiumId(UUID uniqueId2) {
      this.premiumId = uniqueId2;
   }

   @Override
   public String getLastNickname() {
      return this.lastNickname;
   }

   public void setLastNickname(String str) {
      this.lastNickname = str;
   }

   @Override
   public String getEmailAddress() {
      return this.emailAddress;
   }

   public void setEmailAddress(String str) {
      this.emailAddress = str;
   }

   @Override
   public String getHashedPassword() {
      return this.hashedPassword;
   }

   public void setHashedPassword(String str) {
      this.hashedPassword = str;
   }

   @Override
   public String getVerificationToken() {
      return this.verificationToken;
   }

   public void setVerificationToken(String str) {
      this.verificationToken = str;
   }

   @Override
   public Instant getSessionExpires() {
      return this.sessionExpires;
   }

   public void setSessionExpires(Instant instant) {
      this.sessionExpires = instant;
   }

   @Override
   public String getLastServer() {
      return this.lastServer;
   }

   public void setLastServer(String str) {
      this.lastServer = str;
   }

   @Override
   public Instant getLastSeen() {
      return this.lastSeen;
   }

   public void setLastSeen(Instant instant) {
      this.lastSeen = instant;
   }

   @Override
   public String getLastAddress() {
      return this.lastAddress;
   }

   public void setLastAddress(String str) {
      this.lastAddress = str;
   }

   @Override
   public Instant getFirstSeen() {
      return this.firstSeen;
   }

   public void setFirstSeen(Instant instant) {
      this.firstSeen = instant;
   }

   @Override
   public String getFirstAddress() {
      return this.firstAddress;
   }

   public void setFirstAddress(String str) {
      this.firstAddress = str;
   }

   public UserProfile() {
      this.captchaCode = "";
   }

   public UserProfile(UUID uniqueId2) {
      this.uniqueId = uniqueId2;
      this.captchaCode = "";
   }

   public String getPreviousNickname() {
      return this.previousNickname;
   }

   public void setPreviousNickname(String str) {
      this.previousNickname = str;
   }

   public boolean hasPendingConfirmation() {
      return this.confirmableCommand != null && this.confirmationExpiresAt > System.currentTimeMillis();
   }

   public void setConfirmableCommand(Runnable task) {
      Objects.requireNonNull(task, "confirmableCommand");
      this.confirmableCommand = task;
      this.confirmationExpiresAt = System.currentTimeMillis() + Duration.ofMinutes(2L).toMillis();
   }

   public void executeConfirmableCommand() {
      Objects.requireNonNull(this.confirmableCommand, "confirmableCommand");
      this.confirmableCommand.run();
      this.confirmableCommand = null;
      this.confirmationExpiresAt = 0L;
   }

   public void clearConfirmableCommand() {
      this.confirmableCommand = null;
      this.confirmationExpiresAt = 0L;
   }

   @Override
   public String toString() {
      return String.format("User[uniqueId=%s, username=%s, premiumId=%s]", this.uniqueId, this.lastNickname, this.premiumId);
   }

   @Override
   public boolean hasLastNickname() {
      return this.lastNickname != null;
   }

   @Override
   public boolean hasHashedPassword() {
      return this.hashedPassword != null;
   }

   @Override
   public boolean hasVerificationToken() {
      return this.verificationToken != null && !this.verificationToken.isEmpty();
   }

   @Override
   public boolean hasEmailAddress() {
      return this.emailAddress != null;
   }

   @Override
   public boolean hasSession() {
      return this.sessionExpires != null;
   }

   @Override
   public boolean hasLastServer() {
      return this.lastServer != null;
   }

   @Override
   public boolean hasLastAddress() {
      return this.lastAddress != null;
   }

   @Override
   public boolean hasLastSeen() {
      return this.lastSeen != null;
   }

   @Override
   public boolean hasFirstAddress() {
      return this.firstAddress != null;
   }

   @Override
   public boolean hasFirstSeen() {
      return this.firstSeen != null;
   }

   @Override
   public boolean isBedrock() {
      return this.uniqueId.getMostSignificantBits() == 0L;
   }

   @Override
   public boolean isPremium() {
      return this.premiumId != null;
   }

   @Override
   public boolean isRegistered() {
      return this.isBedrock() || this.isPremium() || this.hasHashedPassword();
   }

   @Override
   public boolean isLogged() {
      return this.logged;
   }

   public long getAuthDeadlineMillis() {
      return this.authDeadlineMillis;
   }

   public boolean isInitialServerConnected() {
      return this.initialServerConnected;
   }

   public boolean hasPendingVerificationToken() {
      return this.pendingVerificationToken != null;
   }

   public boolean hasRecoveryCode() {
      return this.getRecoveryCode() != null;
   }

   public UserProfile.AuthState getAuthState() {
      if (this.isPremium()) {
         return UserProfile.AuthState.PREMIUM;
      } else if (this.isLogged()) {
         return UserProfile.AuthState.LOGGED;
      } else {
         return this.isRegistered() ? UserProfile.AuthState.REGISTERED : UserProfile.AuthState.UNREGISTERED;
      }
   }

   public String getCaptchaCode() {
      return this.captchaCode;
   }

   public String getRecoveryCode() {
      return SecurityCache.getRecoveryCode(this.uniqueId);
   }

   public String getPendingVerificationToken() {
      return this.pendingVerificationToken;
   }

   public void setLogged(boolean flag) {
      this.logged = flag;
   }

   public void setInitialServerConnected(boolean flag) {
      this.initialServerConnected = flag;
   }

   public void setAuthDeadlineMillis(long value) {
      this.authDeadlineMillis = value;
   }

   public void setCaptchaCode(String str) {
      this.captchaCode = str;
   }

   public void setRecoveryCode(String str) {
      if (str != null) {
         SecurityCache.putRecoveryCode(this.uniqueId, str);
      } else {
         SecurityCache.invalidateRecoveryCode(this.uniqueId);
      }
   }

   public void setPendingVerificationToken(String str) {
      this.pendingVerificationToken = str;
   }

   public enum AuthState {
      PREMIUM,
      LOGGED,
      REGISTERED,
      UNREGISTERED,
      UNKNOWN;

      public boolean isAuthenticated() {
         return this.equals(PREMIUM) || this.equals(LOGGED);
      }
   }
}
