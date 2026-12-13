package com.jakub.jpremium.common.storage;

import com.zaxxer.hikari.HikariConfig;

public class MariaDbConnectionFactory extends HikariConnectionFactory {
   public MariaDbConnectionFactory(DatabaseCredentials credentials) {
      super(credentials);
   }

   @Override
   protected void configureDataSource(DatabaseCredentials credentials, HikariConfig hikariConfig) {
      hikariConfig.setDriverClassName("com.jakub.jpremium.library.org.mariadb.jdbc.Driver");
      hikariConfig.setJdbcUrl(String.format("jdbc:mariadb://%s/%s", credentials.getAddress(), credentials.getDatabase()));
   }
}
