package com.jakub.jpremium.velocity;

import com.velocitypowered.api.proxy.ProxyServer;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Logger;
import javax.net.ssl.HttpsURLConnection;

public class VelocityLicenseChecker {
   private static final String a = "1";
   private static final String b = "2";
   private static final String c = "3";
   private static final String d = "https://raw.githubusercontent.com/Jakubson/Assets/main/license/jpremium/blocked_users.txt";
   private static final String e = "https://raw.githubusercontent.com/Jakubson/Assets/main/license/jpremium/blocked_nonce.txt";
   private final JPremiumVelocity f;
   private final Logger g;
   private final ProxyServer h;

   public VelocityLicenseChecker(JPremiumVelocity plugin) {
      this.f = plugin;
      this.g = plugin.getLogger();
      this.h = plugin.getProxy();
   }

   public boolean a() {
      return true;
   }

   private Set<String> a(String str) throws IOException {
      URL url = new URL(str);
      HttpsURLConnection connection = (HttpsURLConnection)url.openConnection();
      connection.setDoOutput(true);
      connection.setUseCaches(false);
      connection.setConnectTimeout(5000);
      connection.setReadTimeout(5000);
      connection.setRequestProperty("User-Agent", "JPremium");
      int num = connection.getResponseCode();
      if (num != 200) {
         return new HashSet<>();
      }

      HashSet set = new HashSet();
      InputStream inputStream = connection.getInputStream();
      InputStreamReader reader = new InputStreamReader(inputStream);
      BufferedReader reader2 = new BufferedReader(reader);

      String str2;
      while ((str2 = reader2.readLine()) != null) {
         set.add(str2);
      }

      return set;
   }
}
