package com.jakub.jpremium.common.dependency;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class JarRelocatorHelper {
   public static final Set<Dependency> RELOCATOR_DEPENDENCIES = EnumSet.of(Dependency.ASM, Dependency.ASM_COMMONS, Dependency.JAR_RELOCATOR);
   private static final String RELOCATOR_CLASS = "me.lucko.jarrelocator.JarRelocator";
   private static final String RUN_METHOD = "run";
   private final Constructor<?> constructor;
   private final Method runMethod;

   public JarRelocatorHelper(DependencyManager dependencyManager) {
      IsolatedClassLoader classLoader = null;

      try {
         classLoader = dependencyManager.loadIsolated(RELOCATOR_DEPENDENCIES);
         Class clazz = classLoader.loadClass("me.lucko.jarrelocator.JarRelocator");
         this.constructor = clazz.getDeclaredConstructor(File.class, File.class, Map.class);
         this.constructor.setAccessible(true);
         this.runMethod = clazz.getDeclaredMethod("run");
         this.runMethod.setAccessible(true);
      } catch (Exception ex) {
         try {
            if (classLoader != null) {
               classLoader.close();
            }
         } catch (IOException ex2) {
            ex.addSuppressed(ex2);
         }

         throw new RuntimeException(ex);
      }
   }

   public void relocate(Path path, Path path2, Set<Dependency.Relocation> set) throws ReflectiveOperationException {
      HashMap map = new HashMap();

      for (Dependency.Relocation relocation : set) {
         map.put(relocation.a(), relocation.b());
      }

      Object obj = this.constructor.newInstance(path.toFile(), path2.toFile(), map);
      this.runMethod.invoke(obj);
   }
}
