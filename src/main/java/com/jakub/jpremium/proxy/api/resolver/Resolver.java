package com.jakub.jpremium.proxy.api.resolver;

import java.util.Optional;

public interface Resolver {
   Optional<Profile> fetchProfile(String str);
}
