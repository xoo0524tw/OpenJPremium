package com.jakub.jpremium.common.storage;

import com.zaxxer.hikari.HikariConfig;

public class PostgreSqlConnectionFactory extends HikariConnectionFactory {
   public PostgreSqlConnectionFactory(DatabaseCredentials credentials) {
      super(credentials);
   }

   @Override
   protected void configureDataSource(DatabaseCredentials credentials, HikariConfig hikariConfig) {
      hikariConfig.setDriverClassName("org.postgresql.Driver");
      hikariConfig.setJdbcUrl(String.format("jdbc:postgresql://%s/%s", credentials.getAddress(), credentials.getDatabase()));
   }
}
