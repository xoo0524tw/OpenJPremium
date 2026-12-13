package com.jakub.jpremium.common.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public class StringUtil {
   private StringUtil() {
      throw new AssertionError();
   }

   public static String formatNullDelimited(String str) {
      return Base64.getEncoder().encodeToString(str.getBytes(StandardCharsets.UTF_8));
   }

   public static UUID parseUuid(String str) {
      return UUID.fromString(str.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
   }

   public static boolean isClassPresent(String str) {
      try {
         Class.forName(str);
         return true;
      } catch (ClassNotFoundException ex) {
         return false;
      }
   }
}
