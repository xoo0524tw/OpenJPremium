package com.jakub.jpremium.common.util;

import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;

public class BackendTextUtil {
   private BackendTextUtil() {
      throw new AssertionError();
   }

   public static int clampHotbarSlot(int num) {
      return (num >= 0 && num <= 9 ? num : 0) - 1;
   }

   public static String colorize(String str) {
      return ChatColor.translateAlternateColorCodes('&', str);
   }

   public static String sanitizeCaptchaText(String str) {
      return str.replaceAll("[^a-zA-Z0-9 %_]", "?");
   }

   public static Location parseLocation(String str) {
      String[] args = str.split("/");
      if (Objects.equals(args.length, 6)) {
         double value = Double.parseDouble(args[1]);
         double value2 = Double.parseDouble(args[2]);
         double value3 = Double.parseDouble(args[3]);
         float ratio = Float.parseFloat(args[4]);
         float ratio2 = Float.parseFloat(args[5]);
         return new Location(Bukkit.getWorld(args[0]), value, value2, value3, ratio, ratio2);
      } else {
         return null;
      }
   }
}
