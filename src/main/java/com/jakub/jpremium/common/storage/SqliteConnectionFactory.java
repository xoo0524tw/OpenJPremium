package com.jakub.jpremium.common.storage;

import com.jakub.jpremium.common.dependency.Dependency;
import com.jakub.jpremium.common.dependency.DependencyManager;
import com.jakub.jpremium.common.dependency.IsolatedClassLoader;
import java.lang.reflect.Constructor;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.EnumSet;
import java.util.Properties;
import java.util.Set;

public class SqliteConnectionFactory extends FlatFileConnectionFactory {
   private static final Set<Dependency> a = EnumSet.of(Dependency.SQLITE_DRIVER, Dependency.SLF4J_API, Dependency.SLF4J_SIMPLE);

   public SqliteConnectionFactory(Path path, DependencyManager dependencyManager) {
      super(path, dependencyManager);
   }

   @Override
   protected Connection createConnection(Path path, DependencyManager dependencyManager) {
      try {
         IsolatedClassLoader classLoader = dependencyManager.loadIsolated(a);
         Class clazz = classLoader.loadClass("org.sqlite.jdbc4.JDBC4Connection");
         Constructor constructor = clazz.getConstructor(String.class, String.class, Properties.class);
         return (Connection)constructor.newInstance(path.toString(), path.toString(), new Properties());
      } catch (Exception ex) {
         throw new RuntimeException(ex);
      }
   }
}
