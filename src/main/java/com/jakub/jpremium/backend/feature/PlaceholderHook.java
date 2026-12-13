package com.jakub.jpremium.backend.feature;

import com.jakub.jpremium.backend.BackendUserManager;

import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

public class PlaceholderHook {
   public static void registerIfEnabled(Plugin plugin2, BackendUserManager userManager) {
      if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
         new JPremiumPlaceholderExpansion(plugin2, userManager).register();
      }
   }
}
