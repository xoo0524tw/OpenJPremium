package com.jakub.jpremium.common.dependency;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;

public class DependencyManager {
   private static final String MAVEN_CENTRAL_URL = "https://repo.maven.apache.org/maven2/";
   private final Logger logger;
   private final Path libsDirectory;
   private final Path relocatedDirectory;
   private final ClasspathAppender classpathAppender;
   private final MessageDigest sha256Digest;
   private JarRelocatorHelper relocator;
   private final Map<Set<Dependency>, IsolatedClassLoader> isolatedLoaders = new ConcurrentHashMap<>();

   public DependencyManager(Path path, Logger logger2, ClasspathAppender classpathAppender2) throws Exception {
      this.logger = logger2;
      this.libsDirectory = path.resolve("libs");
      this.relocatedDirectory = path.resolve("libs").resolve("relocated");
      this.classpathAppender = classpathAppender2;
      this.sha256Digest = MessageDigest.getInstance("SHA-256");
      Files.createDirectories(this.relocatedDirectory);
   }

   public void initRelocator() {
      this.relocator = new JarRelocatorHelper(this);
   }

   public IsolatedClassLoader loadIsolated(Set<Dependency> set) throws Exception {
      IsolatedClassLoader classLoader = this.isolatedLoaders.get(set);
      if (classLoader != null) {
         return classLoader;
      }

      ArrayList<URL> list = new ArrayList<>();

      for (Dependency dependency2 : set) {
         list.add(this.downloadAndRelocate(dependency2).toUri().toURL());
      }

      classLoader = new IsolatedClassLoader(list.toArray(URL[]::new));
      this.isolatedLoaders.put(set, classLoader);
      return classLoader;
   }

   public void loadDependencies(Set<Dependency> set) throws Exception {
      for (Dependency dependency2 : set) {
         Path path = this.downloadAndRelocate(dependency2);
         this.classpathAppender.addJarToClasspath(path);
      }
   }

   private Path downloadAndRelocate(Dependency dependency2) throws Exception {
      Path path = this.libsDirectory.resolve(dependency2.getFilename());
      if (Files.notExists(path)) {
         this.logger.info("Downloading: {}", dependency2.getFilename());
         URL url = new URL("https://repo.maven.apache.org/maven2/" + dependency2.getRepositoryPath());
         URLConnection connection = url.openConnection();
         connection.setConnectTimeout(5000);
         connection.setReadTimeout(5000);

         try (InputStream inputStream = url.openStream()) {
            byte[] bytes = inputStream.readAllBytes();
            byte[] bytes2 = this.sha256Digest.digest(bytes);
            if (!Arrays.equals(bytes2, dependency2.getChecksum())) {
               throw new IOException(
                  "Invalid checksum for "
                     + dependency2.getFilename()
                     + " Expected: %s, Actual: %s".formatted(Base64.getEncoder().encodeToString(dependency2.getChecksum()), Base64.getEncoder().encodeToString(bytes2))
               );
            }

            Files.write(path, bytes);
         }

         this.logger.info("Downloaded: {}", dependency2.getFilename());
      }

      return this.relocateIfNeeded(dependency2);
   }

   private Path relocateIfNeeded(Dependency dependency2) throws Exception {
      Path path = this.libsDirectory.resolve(dependency2.getFilename());
      Path path2 = this.relocatedDirectory.resolve(dependency2.getFilename());
      if (dependency2.getRelocations().isEmpty()) {
         return path;
      }

      if (Files.notExists(path2)) {
         this.logger.info("Relocating: {}", dependency2.getFilename());
         this.relocator.relocate(path, path2, dependency2.getRelocations());
         this.logger.info("Relocated: {}", dependency2.getFilename());
      }

      return path2;
   }

   public void closeIsolatedLoaders() {
      for (IsolatedClassLoader classLoader : this.isolatedLoaders.values()) {
         try {
            classLoader.close();
         } catch (IOException ex) {
            this.logger.error("An error occurred during closing an isolated class loader!", ex);
         }
      }
   }
}
