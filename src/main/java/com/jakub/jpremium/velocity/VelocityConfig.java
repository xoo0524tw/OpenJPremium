package com.jakub.jpremium.velocity;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader.Builder;

public class VelocityConfig {
   private final JPremiumVelocity a;
   private final String b;
   private ConfigurationNode c;

   public VelocityConfig(JPremiumVelocity plugin, String str) {
      this.a = plugin;
      this.b = str;
   }

   public int getInt(String str) {
      return this.c.node(new Object[]{str}).getInt();
   }

   public boolean getBoolean(String str) {
      return this.c.node(new Object[]{str}).getBoolean();
   }

   public String getString(String str) {
      return this.c.node(new Object[]{str}).getString();
   }

   public List<String> getStringList(String str) {
      ConfigurationNode node2 = this.c.node(new Object[]{str});
      if (node2.isList() && !node2.empty()) {
         try {
            return new ArrayList<>(node2.getList(String.class));
         } catch (SerializationException ex) {
            throw new RuntimeException(ex);
         }
      } else {
         return new ArrayList<>();
      }
   }

   public <T extends Enum<T>> T getEnum(Class<T> clazz, String str) {
      return Enum.valueOf(clazz, this.getString(str));
   }

   public <T extends Enum<T>> T getEnumOrDefault(Class<T> clazz, String str, T t) {
      return Enum.valueOf(clazz, this.c.node(new Object[]{str}).getString(t.name()));
   }

   public void reload() throws IOException {
      this.c = ((Builder)YamlConfigurationLoader.builder().path(this.a.extractResource(this.b))).build().load();
   }
}
