package com.jakub.jpremium.common.dependency;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.Collection;
import sun.misc.Unsafe;

public abstract class UrlClassLoaderInjector {
   private final URLClassLoader classLoader;

   public static UrlClassLoaderInjector create(URLClassLoader classLoader2) {
      if (UrlClassLoaderInjector.b.a()) {
         return new UrlClassLoaderInjector.b(classLoader2);
      } else {
         return UrlClassLoaderInjector.c.a() ? new UrlClassLoaderInjector.c(classLoader2) : UrlClassLoaderInjector.a.a;
      }
   }

   protected UrlClassLoaderInjector(URLClassLoader classLoader2) {
      this.classLoader = classLoader2;
   }

   public abstract void addUrl(URL url);

   private static void throwUnsupported(Throwable ex) {
      throw new UnsupportedOperationException(
         "JPremium is unable to inject into the plugin URLClassLoader.\nYou may be able to fix this problem by adding the following command-line argument directly after the 'java' command in your start script: \n'--add-opens java.base/java.lang=ALL-UNNAMED'",
         ex
      );
   }

   private static class a extends UrlClassLoaderInjector {
      private static final UrlClassLoaderInjector.a a = new UrlClassLoaderInjector.a();

      private a() {
         super(null);
      }

      @Override
      public void addUrl(URL url) {
         UrlClassLoaderInjector.throwUnsupported((Throwable)null);
      }
   }

   private static class b extends UrlClassLoaderInjector {
      private static final Method a;

      private static boolean a() {
         return a != null;
      }

      private b(URLClassLoader classLoader2) {
         super(classLoader2);
      }

      @Override
      public void addUrl(URL classLoader2) {
         try {
            a.invoke(super.classLoader, classLoader2);
         } catch (ReflectiveOperationException ex) {
            UrlClassLoaderInjector.throwUnsupported(ex);
         }
      }

      static {
         Method method;
         try {
            method = URLClassLoader.class.getDeclaredMethod("addURL", URL.class);
            method.setAccessible(true);
         } catch (Exception ex2) {
            method = null;
         }

         a = method;
      }
   }

   private static class c extends UrlClassLoaderInjector {
      private static final Unsafe a;
      private final Collection<URL> b;
      private final Collection<URL> c;

      private static boolean a() {
         return a != null;
      }

      private c(URLClassLoader classLoader2) {
         super(classLoader2);

         Collection collection;
         Collection collection2;
         try {
            Object obj = a(URLClassLoader.class, classLoader2, "ucp");
            collection = (Collection)a(obj.getClass(), obj, "unopenedUrls");
            collection2 = (Collection)a(obj.getClass(), obj, "path");
         } catch (Throwable ex) {
            collection = null;
            collection2 = null;
         }

         this.b = collection;
         this.c = collection2;
      }

      private static Object a(Class<?> clazz, Object classLoader2, String collection) throws NoSuchFieldException {
         Field collection2 = clazz.getDeclaredField(collection);
         long obj = a.objectFieldOffset(collection2);
         return a.getObject(classLoader2, obj);
      }

      @Override
      public void addUrl(URL classLoader2) {
         if (this.b == null || this.c == null) {
            UrlClassLoaderInjector.throwUnsupported(new NullPointerException("unopenedURLs or pathURLs"));
         }

         synchronized (this.b) {
            this.b.add(classLoader2);
            this.c.add(classLoader2);
         }
      }

      static {
         Unsafe clazz;
         try {
            Field classLoader2 = Unsafe.class.getDeclaredField("theUnsafe");
            classLoader2.setAccessible(true);
            clazz = (Unsafe)classLoader2.get(null);
         } catch (Throwable collection) {
            clazz = null;
         }

         a = clazz;
      }
   }
}
