package com.jakub.jpremium.backend.handshake;

import com.jakub.jpremium.backend.BackendConfig;

import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.common.util.StringUtil;
import java.util.UUID;
import java.util.logging.Logger;

public class HandshakeValidator {
   private static final String ERR_DECODE = "An unexpected exception occurred during decoding the handshake packet (%s)!";
   private static final String b = "The handshake packet is too large (%s) - maximum is 8000!";
   private static final String c = "The handshake packet contains incorrect arguments count (%s)!";
   private static final String d = "The handshake packet contains an incorrect access token (%s)!";
   private final Logger e;
   private final BackendConfig f;

   public HandshakeValidator(Logger logger, BackendConfig config) {
      this.e = logger;
      this.f = config;
   }

   public HandshakeValidator.Result validate(String str) {
      try {
         return this.b(str);
      } catch (Throwable ex) {
         this.a("An unexpected exception occurred during decoding the handshake packet (%s)!", StringUtil.formatNullDelimited(str));
         ex.printStackTrace();
         return HandshakeValidator.Result.invalid();
      }
   }

   private HandshakeValidator.Result b(String str) {
      if (str.length() > 8000) {
         this.a("The handshake packet is too large (%s) - maximum is 8000!", str.length());
         return HandshakeValidator.Result.invalid();
      } else {
         String[] args = str.split("\u0000");
         if (args.length != 3 && args.length != 4) {
            this.a("The handshake packet contains incorrect arguments count (%s)!", StringUtil.formatNullDelimited(str));
            return HandshakeValidator.Result.invalid();
         } else {
            String str2 = args[0];
            String str3 = args[1];
            String str4 = args[2];
            String str5 = args.length > 3 ? args[3] : "[]";
            String str6 = this.f.getAccessToken();
            if (!str6.equals(str2)) {
               this.a("The handshake packet contains an incorrect access token (%s)!", StringUtil.formatNullDelimited(str));
               return HandshakeValidator.Result.invalid();
            } else {
               return HandshakeValidator.Result.valid(CommonUtil.parseUuidUndashed(str4), str3, str5);
            }
         }
      }
   }

   private void a(String str, Object... values) {
      this.e.warning(String.format(str, values));
   }

   public static class Result {
      private static final HandshakeValidator.Result a = new HandshakeValidator.Result(null, null, null);
      private final UUID b;
      private final String c;
      private final String d;

      public UUID getUniqueId() {
         return this.b;
      }

      public String getHost() {
         return this.c;
      }

      public String getPropertiesJson() {
         return this.d;
      }

      public boolean isValid() {
         return this.b != null && this.c != null && this.d != null;
      }

      private Result(UUID uniqueId, String str, String str2) {
         this.b = uniqueId;
         this.c = str;
         this.d = str2;
      }

      public String formatForwardedHost() {
         return "\u0000" + this.c + "\u0000" + this.b + "\u0000" + this.d;
      }

      public static HandshakeValidator.Result invalid() {
         return a;
      }

      public static HandshakeValidator.Result valid(UUID uniqueId2, String uniqueId, String str) {
         return new HandshakeValidator.Result(uniqueId2, uniqueId, str);
      }
   }
}
