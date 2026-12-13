package com.jakub.jpremium.common.crypto;

import org.mindrot.jbcrypt.BCrypt;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Objects;

public class PasswordHasher {
   private static final PasswordHasher.ShaStrategy sha256Hasher = new PasswordHasher.ShaStrategy(PasswordHasher.Algorithm.SHA256);
   private static final PasswordHasher.ShaStrategy sha512Hasher = new PasswordHasher.ShaStrategy(PasswordHasher.Algorithm.SHA512);
   private static final PasswordHasher.BCryptStrategy bcryptHasher = new PasswordHasher.BCryptStrategy();

   private PasswordHasher() {
      throw new AssertionError();
   }

   public static String hash(PasswordHasher.Algorithm algorithm, String str) {
      switch (algorithm) {
         case SHA256:
            return sha256Hasher.b(str);
         case SHA512:
            return sha512Hasher.b(str);
         case BCRYPT:
            return bcryptHasher.a(str);
         default:
            throw new IllegalArgumentException();
      }
   }

   public static boolean verify(String str, String str2) {
      PasswordHasher.Algorithm algorithm = PasswordHasher.Algorithm.valueOf(str2.split("\\$")[0]);
      switch (algorithm) {
         case SHA256:
            return sha256Hasher.a(str, str2);
         case SHA512:
            return sha512Hasher.a(str, str2);
         case BCRYPT:
            return bcryptHasher.a(str, str2);
         default:
            throw new IllegalArgumentException();
      }
   }

   public static boolean needsRehash(PasswordHasher.Algorithm algorithm, String str) {
      PasswordHasher.Algorithm algorithm2 = PasswordHasher.Algorithm.valueOf(str.split("\\$")[0]);
      return !Objects.equals(algorithm, algorithm2);
   }

   public enum Algorithm {
      SHA256("SHA-256", 64),
      SHA512("SHA-512", 128),
      BCRYPT("BCRYPT", -1);

      private final String name;
      private final int bits;

      Algorithm(String name, int bits) {
         this.name = name;
         this.bits = bits;
      }
   }

   private static class BCryptStrategy {
      private String a(String str) {
         String str2 = BCrypt.gensalt();
         String str3 = BCrypt.hashpw(str, str2);
         return str3.replace("$2a", "BCRYPT");
      }

      private boolean a(String str, String str2) {
         String str3 = str2.replace("BCRYPT", "$2a");
         return BCrypt.checkpw(str, str3);
      }
   }

   private static class ShaStrategy {
      private final PasswordHasher.Algorithm a;
      private final SecureRandom b;
      private final MessageDigest c;

      private ShaStrategy(PasswordHasher.Algorithm algorithm) {
         try {
            this.a = algorithm;
            this.b = new SecureRandom();
            this.c = MessageDigest.getInstance(algorithm.name);
         } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException(ex);
         }
      }

      private String a() {
         byte[] algorithm = new byte[16];
         this.b.nextBytes(algorithm);
         return String.format("%016x", new BigInteger(1, algorithm));
      }

      private String a(String algorithm) {
         byte[] bytes = algorithm.getBytes();
         byte[] ex = this.c.digest(bytes);
         return String.format("%0" + this.a.bits + "x", new BigInteger(1, ex));
      }

      private String b(String algorithm) {
         String bytes = this.a();
         String ex = this.a(algorithm);
         String str = this.a(ex + bytes);
         return this.a + "$" + bytes + "$" + str;
      }

      private boolean a(String algorithm, String bytes) {
         String[] ex = bytes.split("\\$");
         String str = ex[1];
         String str2 = ex[2];
         String str3 = this.a(this.a(algorithm) + str);
         return str3.equals(str2);
      }
   }
}
