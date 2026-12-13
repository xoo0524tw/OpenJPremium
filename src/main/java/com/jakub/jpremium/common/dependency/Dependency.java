package com.jakub.jpremium.common.dependency;

import java.util.Base64;
import java.util.Set;

public enum Dependency {
   ASM("org{}ow2{}asm", "asm", "9.7", "rfRtXjSUC98Ujs3Sap7o7qlElqcgNP9xQQZrPupcTp0="),
   ASM_COMMONS("org{}ow2{}asm", "asm-commons", "9.7", "OJvCR5WOBJ/JoECNOYySxtNwwYA1EgOV1Muh2dkwS3o="),
   JAR_RELOCATOR("me{}lucko", "jar-relocator", "1.7", "b30RhOF6kHiHl+O5suNLh/+eAr1iOFEFLXhwkHHDu4I="),
   SLF4J_API("org{}slf4j", "slf4j-api", "2.0.16", "oSV43eG6AL2bgW04iguHmSjQC6s8g8JA9wE79BlsV5o="),
   SLF4J_SIMPLE("org{}slf4j", "slf4j-simple", "2.0.16", "7/wyAYZYvqCdHgjH0QYMytRsCGlg9YPQfdf/6cEXKkc="),
   SQLITE_DRIVER("org{}xerial", "sqlite-jdbc", "3.46.0.1", "NUEGZh3+r3IWRYEZ4r6crEahCEMnzF7uAgKRaDcAbh4="),
   MYSQL_DRIVER("com{}mysql", "mysql-connector-j", "9.0.0", "oiHEEGt/5opFkSzb+DUfG0OtPFOkPDvJZhgcwU+G+jA=", Dependency.Relocation.of("com{}mysql")),
   MARIADB_DRIVER(
      "org{}mariadb{}jdbc", "mariadb-java-client", "3.4.1", "9g5LKC8fS9t08KJkNrpweKXkgLb2cC9qe0XZul5gSiQ=", Dependency.Relocation.of("org{}mariadb")
   ),
   POSTGRESQL_DRIVER("org{}postgresql", "postgresql", "42.7.3", "omRMv7obqhRf9+jI71gqbu16fsTKeS9/BUEivex1Ymg=", Dependency.Relocation.of("org{}postgresql")),
   HIKARI_CP("com{}zaxxer", "HikariCP", "5.1.0", "pHpu5iN5aU7lLDADbwkxty+a7iqAHVkDQe2CvYOeITQ=", Dependency.Relocation.of("com{}zaxxer{}hikari")),
   CAFFEINE_CACHE(
      "com.github.ben-manes.caffeine",
      "caffeine",
      "3.1.8",
      "fdFfnfG+I4/6o2fOb1VnN6iAMd5ClNrRju9XxHTd8dM=",
      Dependency.Relocation.of("com{}github{}benmanes{}caffeine")
   ),
   JAKARTA_ACTIVATION(
      "com{}sun{}activation",
      "jakarta{}activation",
      "2.0.1",
      "ueJLfdbgdJVWLqllMb4xMMltuk144d/Yitu96/QzKHE=",
      Dependency.Relocation.of("jakarta"),
      Dependency.Relocation.of("com{}sun{}activation")
   ),
   JAKARTA_MAIL(
      "com{}sun{}mail",
      "jakarta{}mail",
      "2.0.1",
      "iYi9veki7hc9txeeIzk90iWPO2T3CPQQguA/DgSUzCM=",
      Dependency.Relocation.of("jakarta"),
      Dependency.Relocation.of("com{}sun{}mail")
   );

   private static final String FILENAME_FORMAT = "%s-%s.jar";
   private static final String REPOSITORY_FORMAT = "%s/%s/%s/%s-%s.jar";
   private static final String RELOCATION_FORMAT = "com.jakub.jpremium.library.%s";
   private final String filename;
   private final String repository;
   private final Set<Dependency.Relocation> relocations;
   private final byte[] checksum;

   public String getFilename() {
      return this.filename;
   }

   public String getRepositoryPath() {
      return this.repository;
   }

   public Set<Dependency.Relocation> getRelocations() {
      return this.relocations;
   }

   public byte[] getChecksum() {
      return this.checksum;
   }

   Dependency(String groupId, String artifactId, String version, String checksumBase64, Dependency.Relocation... relocations) {
      this.filename = String.format("%s-%s.jar", decodeDots(artifactId), version);
      this.repository = String.format("%s/%s/%s/%s-%s.jar", decodeDots(groupId).replace(".", "/"), decodeDots(artifactId), version, decodeDots(artifactId), version);
      this.checksum = Base64.getDecoder().decode(checksumBase64);
      this.relocations = Set.of(relocations);
   }

   private static String decodeDots(String str) {
      return str.replace("{}", ".");
   }

   public record Relocation(String a, String b) {
      public static Dependency.Relocation of(String str) {
         return new Dependency.Relocation(Dependency.decodeDots(str), String.format("com.jakub.jpremium.library.%s", Dependency.decodeDots(str)));
      }
   }
}
