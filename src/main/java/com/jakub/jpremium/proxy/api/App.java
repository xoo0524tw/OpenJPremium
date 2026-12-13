package com.jakub.jpremium.proxy.api;

import com.jakub.jpremium.proxy.api.user.User;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface App {
   Set<? extends User> getUserProfiles();

   Optional<? extends User> getUserProfileByUniqueId(UUID uniqueId);

   Optional<? extends User> getUserProfileByPremiumId(UUID uniqueId);

   Optional<? extends User> getUserProfileByNickname(String uniqueId);

   Optional<? extends User> fetchUserProfileByUniqueId(UUID uniqueId);

   Optional<? extends User> fetchUserProfileByPremiumId(UUID uniqueId);

   Optional<? extends User> fetchUserProfileByNickname(String uniqueId);

   void forceLogin(User uniqueId);

   void forceRegister(User uniqueId, String str);

   void forceUnregister(User uniqueId);

   void forceChangePassword(User uniqueId, String str);

   void forceCreatePassword(User uniqueId, String str);

   void forcePremium(User uniqueId);

   void forceCracked(User uniqueId);

   void forceStartSession(User uniqueId);

   void forceDestroySession(User uniqueId);

   void forceChangeEmailAddress(User uniqueId, String str);

   void forcePurgeUserProfile(User uniqueId);

   @Deprecated
   void forceRecoveryPassword(User uniqueId);

   boolean validatePassword(User uniqueId, String str);

   boolean validateSecondFactorCode(User uniqueId, int str);

   static App getApp() {
      return JPremiumApi.getApp();
   }
}
