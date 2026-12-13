package com.jakub.jpremium.common.exception;

public class LoginDeniedException extends Exception {
   private final String messageKey;
   private final String nickname;
   private final Boolean forcedOffline;

   public String getMessageKey() {
      return this.messageKey;
   }

   public String getNickname() {
      return this.nickname;
   }

   public Boolean isForcedOffline() {
      return this.forcedOffline;
   }

   public LoginDeniedException(String str) {
      this(str, "", false);
   }

   public LoginDeniedException(String str, String str2) {
      this(str, str2, false);
   }

   public LoginDeniedException(String str, Boolean flag) {
      this(str, "", flag);
   }

   public LoginDeniedException(String str, String str2, Boolean flag) {
      this.messageKey = str;
      this.nickname = str2;
      this.forcedOffline = flag;
   }
}
