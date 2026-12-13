package com.jakub.jpremium.proxy.api.resolver;

import java.util.Optional;

public class CustomResolverProvider {
   private static Resolver resolver;

   public static Optional<Resolver> getResolver() {
      return Optional.ofNullable(resolver);
   }

   public static void setResolver(Resolver resolver2) {
      resolver = resolver2;
   }
}
