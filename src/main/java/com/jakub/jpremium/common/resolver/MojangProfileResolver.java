package com.jakub.jpremium.common.resolver;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.jakub.jpremium.proxy.api.resolver.Profile;
import com.jakub.jpremium.proxy.api.resolver.Resolver;
import com.jakub.jpremium.proxy.api.resolver.ResolverException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

public class MojangProfileResolver implements Resolver {
   private static final String MOJANG_API_URL = "https://api.mojang.com/users/profiles/minecraft/%s";
   private static final String MINECRAFT_SERVICES_URL = "https://api.minecraftservices.com/minecraft/profile/lookup/name/%s";
   private static final String ERR_STATUS_CODE = "API returned an unexpected status code: %s";
   private static final String ERR_FETCH_FAILED = "Could not fetch profile! Mojang error: %s; Minecraft error: %s";
   private final Gson gson;
   private final Cache<String, Optional<Profile>> profileCache = Caffeine.newBuilder().expireAfterWrite(Duration.ofMinutes(45L)).build();

   public MojangProfileResolver(Gson gson2) {
      this.gson = Objects.requireNonNull(gson2);
   }

   @Override
   public Optional<Profile> fetchProfile(String str) {
      return (Optional<Profile>)this.profileCache
         .get(
            str.toLowerCase(Locale.ROOT),
            val -> {
               try {
                  return this.queryEndpoint("https://api.mojang.com/users/profiles/minecraft/%s", val);
               } catch (IOException | InterruptedException ex) {
                  try {
                     return this.queryEndpoint("https://api.minecraftservices.com/minecraft/profile/lookup/name/%s", val);
                  } catch (IOException | InterruptedException ex2) {
                     throw new ResolverException(
                        String.format("Could not fetch profile! Mojang error: %s; Minecraft error: %s", ex.getMessage(), ex2.getMessage())
                     );
                  }
               }
            }
         );
   }

   private Optional<Profile> queryEndpoint(String str, String str2) throws IOException, InterruptedException {
      String str3 = String.format(str, str2);
      HttpClient client = HttpClient.newHttpClient();
      HttpRequest request = HttpRequest.newBuilder().timeout(Duration.ofSeconds(5L)).uri(URI.create(str3)).build();
      HttpResponse response = client.send(request, BodyHandlers.ofString());
      switch (response.statusCode()) {
         case 200:
            JsonObject json = (JsonObject)this.gson.fromJson((String)response.body(), JsonObject.class);
            String str4 = json.get("id").getAsString();
            String str5 = json.get("name").getAsString();
            return Optional.of(Profile.of(str4, str5));
         case 204:
         case 404:
            return Optional.empty();
         default:
            throw new IOException(String.format("API returned an unexpected status code: %s", response.statusCode()));
      }
   }
}
