package com.jakub.jpremium.proxy.api.user;

import java.time.Instant;
import java.util.UUID;

public interface User {
   UUID getUniqueId();

   UUID getPremiumId();

   String getLastNickname();

   String getHashedPassword();

   String getVerificationToken();

   String getEmailAddress();

   Instant getSessionExpires();

   String getLastServer();

   String getLastAddress();

   Instant getLastSeen();

   String getFirstAddress();

   Instant getFirstSeen();

   boolean hasLastNickname();

   boolean hasHashedPassword();

   boolean hasVerificationToken();

   boolean hasEmailAddress();

   boolean hasSession();

   boolean hasLastServer();

   boolean hasLastAddress();

   boolean hasLastSeen();

   boolean hasFirstAddress();

   boolean hasFirstSeen();

   boolean isBedrock();

   boolean isPremium();

   boolean isRegistered();

   boolean isLogged();
}
