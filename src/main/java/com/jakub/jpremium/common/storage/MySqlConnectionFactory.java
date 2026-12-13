package com.jakub.jpremium.common.storage;

import com.zaxxer.hikari.HikariConfig;

public class MySqlConnectionFactory extends HikariConnectionFactory {
   public MySqlConnectionFactory(DatabaseCredentials credentials) {
      super(credentials);
   }

   @Override
   protected void configureDataSource(DatabaseCredentials credentials, HikariConfig hikariConfig) {
      hikariConfig.setDriverClassName("com.jakub.jpremium.library.com.mysql.cj.jdbc.Driver");
      hikariConfig.setJdbcUrl(String.format("jdbc:mysql://%s/%s", credentials.getAddress(), credentials.getDatabase()));
      hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
      hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
      hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
      hikariConfig.addDataSourceProperty("useServerPrepStmts", "true");
      hikariConfig.addDataSourceProperty("useLocalSessionState", "true");
      hikariConfig.addDataSourceProperty("rewriteBatchedStatements", "true");
      hikariConfig.addDataSourceProperty("cacheResultSetMetadata", "true");
      hikariConfig.addDataSourceProperty("cacheServerConfiguration", "true");
      hikariConfig.addDataSourceProperty("elideSetAutoCommits", "true");
      hikariConfig.addDataSourceProperty("maintainTimeStats", "false");
   }
}
