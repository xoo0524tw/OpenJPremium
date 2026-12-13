package com.jakub.jpremium.common.user;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class UserManager {
   private final Map<UUID, UserProfile> users = new ConcurrentHashMap<>();

   public Set<UserProfile> getAllUsers() {
      return Set.copyOf(this.users.values());
   }

   public Optional<UserProfile> getByUniqueId(UUID uniqueId) {
      return Optional.ofNullable(this.users.get(uniqueId));
   }

   public void addUser(UserProfile user2) {
      this.users.put(user2.getUniqueId(), user2);
   }

   public void removeUser(UserProfile user2) {
      this.users.remove(user2.getUniqueId());
   }

   public Optional<UserProfile> getByNickname(String str) {
      return this.users.values().stream().filter(val -> str.equalsIgnoreCase(val.getLastNickname())).findFirst();
   }

   public Optional<UserProfile> getByPremiumId(UUID uniqueId) {
      return this.users.values().stream().filter(val -> uniqueId.equals(val.getPremiumId())).findFirst();
   }
}
