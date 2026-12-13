package com.jakub.jpremium.common.util;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class SecurityCache {
   private static Cache<UUID, String> recoveryCodes;
   private static Cache<String, Integer> failedLoginAttempts;

   public static void init(long value, long value2) {
      recoveryCodes = CacheBuilder.newBuilder().expireAfterWrite(Math.max(value, 1L), TimeUnit.MINUTES).build();
      failedLoginAttempts = CacheBuilder.newBuilder().expireAfterWrite(Math.max(value2, 1L), TimeUnit.MINUTES).build();
   }

   public static String getRecoveryCode(UUID uniqueId) {
      return (String)recoveryCodes.getIfPresent(uniqueId);
   }

   public static void putRecoveryCode(UUID uniqueId, String str) {
      recoveryCodes.put(uniqueId, str);
   }

   public static void invalidateRecoveryCode(UUID uniqueId) {
      recoveryCodes.invalidate(uniqueId);
   }

   public static int getFailedLoginAttempts(String str) {
      Integer num = (Integer)failedLoginAttempts.getIfPresent(str);
      return num != null ? num : 0;
   }

   public static void incrementFailedLoginAttempts(String str) {
      Integer num = (Integer)failedLoginAttempts.getIfPresent(str);
      if (num == null) {
         num = 0;
      }

      failedLoginAttempts.put(str, num + 1);
   }
}
