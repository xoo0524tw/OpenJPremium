package com.jakub.jpremium.proxy.api;

import java.util.Objects;

public class JPremiumApi {
   private static App app;

   public static App getApp() {
      if (Objects.isNull(app)) {
         throw new IllegalStateException("App is not initialized yet!");
      } else {
         return app;
      }
   }

   public static synchronized void setApp(App app2) {
      if (Objects.nonNull(app)) {
         throw new IllegalStateException("App is already initialized!");
      }

      app = app2;
   }
}
