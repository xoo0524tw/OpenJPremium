package com.jakub.jpremium.bungee;

import java.io.IOException;
import java.util.List;
import net.md_5.bungee.config.Configuration;
import net.md_5.bungee.config.ConfigurationProvider;
import net.md_5.bungee.config.YamlConfiguration;

public class BungeeConfig {
   private static final ConfigurationProvider a = ConfigurationProvider.getProvider(YamlConfiguration.class);
   private final JPremium b;
   private final String c;
   private Configuration d;

   public BungeeConfig(JPremium plugin, String str) {
      this.b = plugin;
      this.c = str;
   }

   public int getInt(String str) {
      return this.d.getInt(str);
   }

   public boolean getBoolean(String str) {
      return this.d.getBoolean(str);
   }

   public String getString(String str) {
      return this.d.getString(str, null);
   }

   public List<String> getStringList(String str) {
      return this.d.getStringList(str);
   }

   public <T extends Enum<T>> T getEnum(Class<T> clazz, String str) {
      return Enum.valueOf(clazz, this.d.getString(str));
   }

   public <T extends Enum<T>> T getEnumOrDefault(Class<T> clazz, String str, T t) {
      return Enum.valueOf(clazz, this.d.getString(str, t.name()));
   }

   public void reload() throws IOException {
      this.d = a.load(this.b.extractResource(this.c).toFile());
   }
}
