package com.jakub.jpremium.common.storage;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

public abstract class HikariConnectionFactory implements ConnectionFactory {
   private final DatabaseCredentials a;
   private final HikariDataSource b = new HikariDataSource();

   public HikariConnectionFactory(DatabaseCredentials credentials) {
      this.a = Objects.requireNonNull(credentials, "configuration");
   }

   protected abstract void configureDataSource(DatabaseCredentials credentials, HikariConfig hikariConfig);

   @Override
   public void init() {
      this.b.setPoolName("JPremium-Hikari");
      this.b.setUsername(this.a.getUsername());
      this.b.setPassword(this.a.getPassword());
      this.b.setMinimumIdle(this.a.getMinIdle());
      this.b.setMaxLifetime(this.a.getMaxLifetime());
      this.b.setMaximumPoolSize(this.a.getMaxPoolSize());
      this.b.setConnectionTimeout(this.a.getConnectionTimeout());
      this.b.setKeepaliveTime(this.a.getKeepAliveTime());
      this.a.getProperties().forEach(this.b::addDataSourceProperty);
      this.configureDataSource(this.a, this.b);
   }

   @Override
   public void shutdown() {
      this.b.close();
   }

   @Override
   public Connection getConnection() throws SQLException {
      return this.b.getConnection();
   }
}
