package com.jakub.jpremium.common.storage;

import com.jakub.jpremium.common.dependency.DependencyManager;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

public abstract class FlatFileConnectionFactory implements ConnectionFactory {
   private final Path a;
   private final DependencyManager b;
   private NonClosableConnection c;

   public FlatFileConnectionFactory(Path path, DependencyManager dependencyManager) {
      this.a = Objects.requireNonNull(path, "location");
      this.b = Objects.requireNonNull(dependencyManager, "repository");
   }

   protected abstract Connection createConnection(Path path, DependencyManager dependencyManager);

   @Override
   public void init() {
      this.c = new NonClosableConnection(this.createConnection(this.a, this.b));
   }

   @Override
   public void shutdown() throws SQLException {
      this.c.closeUnderlying();
   }

   @Override
   public Connection getConnection() {
      return this.c;
   }
}
