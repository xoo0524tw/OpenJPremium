package com.jakub.jpremium.common.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Arrays;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.regex.Pattern;

public class CommonUtil {
   public static final Pattern DEFAULT_USERNAME_PATTERN = Pattern.compile("[a-zA-Z0-9_]{2,16}");
   public static final Pattern EMAIL_PATTERN = Pattern.compile("[\\S]{2,32}@[\\S]{2,32}\\.[a-zA-Z]{2,16}");
   private static final Random RANDOM = new SecureRandom();
   private static final String ALPHANUMERIC_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
   private static final String UPPER_ALPHANUMERIC_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
   private static final String DIGIT_CHARS = "0123456789";
   public static final Gson GSON = new GsonBuilder()
      .excludeFieldsWithoutExposeAnnotation()
      .registerTypeAdapter(Instant.class, new InstantTypeAdapter().nullSafe())
      .create();

   private CommonUtil() {
      throw new AssertionError();
   }

   public static String randomAlphanumeric(int num) {
      return randomFromAlphabet("ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789", num);
   }

   public static String generateRecoveryCode() {
      return randomFromAlphabet("ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789", 6);
   }

   public static String generateCaptchaCode() {
      return randomFromAlphabet("0123456789", 6);
   }

   private static String randomFromAlphabet(String str, int num) {
      StringBuilder stringBuilder = new StringBuilder(num);

      for (int i = 0; i < num; i++) {
         int num2 = str.length();
         int num3 = RANDOM.nextInt(num2);
         char ch = str.charAt(num3);
         stringBuilder.append(ch);
      }

      return stringBuilder.toString();
   }

   public static UUID offlineUuid(String str) {
      String str2 = "OfflinePlayer:" + str;
      return UUID.nameUUIDFromBytes(str2.getBytes());
   }

   public static <T> T[] prependElement(T[] array, T t) {
      Object[] values = Arrays.copyOf(array, array.length + 1);
      values[0] = t;
      System.arraycopy(array, 0, values, 1, array.length);
      return (T[])values;
   }

   public static <T> T[] dropLastElement(T[] array) {
      Object[] values = Arrays.copyOf(array, array.length - 1);
      System.arraycopy(array, 0, values, 0, array.length - 1);
      return (T[])values;
   }

   public static UUID parseUuidUndashed(String str) {
      return str != null && !str.isEmpty() ? UUID.fromString(str.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5")) : null;
   }

   public static String formatUuidUndashed(UUID uniqueId) {
      return uniqueId == null ? null : uniqueId.toString().replace("-", "");
   }

   public static Instant toInstant(Timestamp timestamp) {
      return timestamp == null ? null : timestamp.toInstant();
   }

   public static Timestamp toTimestamp(Instant instant) {
      return instant == null ? null : Timestamp.from(instant);
   }

   public static String uuidToString(UUID uniqueId) {
      return formatUuidUndashed(uniqueId);
   }

   public static UUID uuidFromString(String str) {
      return parseUuidUndashed(str);
   }

   public static Instant timestampToInstant(Timestamp timestamp) {
      return toInstant(timestamp);
   }

   public static Timestamp instantToTimestamp(Instant instant) {
      return toTimestamp(instant);
   }

   public static Pattern compileUsernamePattern(String str) {
      return str != null && !str.isBlank() ? Pattern.compile(str) : DEFAULT_USERNAME_PATTERN;
   }

   public static Optional<UUID> tryParseUuid(String str) {
      try {
         if (str.length() == 32) {
            return Optional.of(UUID.fromString(str.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5")));
         }

         if (str.length() == 36) {
            return Optional.of(UUID.fromString(str));
         }
      } catch (IllegalArgumentException ex) {
      }

      return Optional.empty();
   }
}
