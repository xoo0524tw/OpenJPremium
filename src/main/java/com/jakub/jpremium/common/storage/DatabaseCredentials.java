package com.jakub.jpremium.common.storage;

import java.util.Map;

public class DatabaseCredentials {
   private String address;
   private String username;
   private String password;
   private String database;
   private int maxPoolSize;
   private int maxLifetime;
   private int minIdle;
   private int keepAliveTime;
   private int connectionTimeout;
   private Map<String, String> properties;

   public String getAddress() {
      return this.address;
   }

   public void setAddress(String str) {
      this.address = str;
   }

   public String getUsername() {
      return this.username;
   }

   public void setUsername(String str) {
      this.username = str;
   }

   public String getPassword() {
      return this.password;
   }

   public void setPassword(String str) {
      this.password = str;
   }

   public String getDatabase() {
      return this.database;
   }

   public void setDatabase(String str) {
      this.database = str;
   }

   public int getMaxPoolSize() {
      return this.maxPoolSize;
   }

   public void setMaxPoolSize(int num) {
      this.maxPoolSize = num;
   }

   public int getMaxLifetime() {
      return this.maxLifetime;
   }

   public void setMaxLifetime(int num) {
      this.maxLifetime = num;
   }

   public int getMinIdle() {
      return this.minIdle;
   }

   public void setMinIdle(int num) {
      this.minIdle = num;
   }

   public int getKeepAliveTime() {
      return this.keepAliveTime;
   }

   public void setKeepAliveTime(int num) {
      this.keepAliveTime = num;
   }

   public int getConnectionTimeout() {
      return this.connectionTimeout;
   }

   public void setConnectionTimeout(int num) {
      this.connectionTimeout = num;
   }

   public Map<String, String> getProperties() {
      return this.properties;
   }

   public void setProperties(Map<String, String> map) {
      this.properties = map;
   }
}
