package com.jakub.jpremium.common.storage;

import com.jakub.jpremium.common.user.UserProfile;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
   Optional<UserProfile> findByUniqueId(UUID uniqueId);

   Optional<UserProfile> findByPremiumId(UUID uniqueId);

   Optional<UserProfile> findByNickname(String uniqueId);

   Collection<UserProfile> findByAddress(String uniqueId);

   void insertUser(UserProfile uniqueId);

   void updateUser(UserProfile uniqueId);

   void deleteUser(UserProfile uniqueId);

   void init();

   void shutdown();
}
