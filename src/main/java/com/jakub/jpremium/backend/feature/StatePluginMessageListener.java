package com.jakub.jpremium.backend.feature;

import com.jakub.jpremium.backend.BackendConfig;
import com.jakub.jpremium.backend.BackendUserManager;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.StringUtil;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.logging.Logger;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class StatePluginMessageListener implements PluginMessageListener {
   private static final String a = "An unexpected error occurred! Please join to the server again! If the error still occur, please contact with the staff!";
   private static final String b = "An unexpected exception occurred during decoding the plugin channel message from %s connection!";
   private static final String c = "The server received an incorrect access token (%s) from %s connection!";
   private final Logger d;
   private final BackendUserManager e;
   private final BackendConfig f;
   private final ItemStack g;

   public StatePluginMessageListener(Logger logger, BackendUserManager userManager, BackendConfig config, ItemStack item) {
      this.d = logger;
      this.e = userManager;
      this.f = config;
      this.g = item;
   }

   public void onPluginMessageReceived(String str, Player player, byte[] bytes) {
      try {
         this.a(player, bytes);
      } catch (Throwable ex) {
         this.a(player, "An unexpected exception occurred during decoding the plugin channel message from %s connection!", player.getName());
         ex.printStackTrace();
      }
   }

   private void a(Player player, byte[] bytes) throws IOException {
      ByteArrayInputStream byteStream = new ByteArrayInputStream(bytes);
      DataInputStream dataStream = new DataInputStream(byteStream);
      String str = this.f.getAccessToken();
      String str2 = dataStream.readUTF();
      String str3 = dataStream.readUTF();
      String str4 = dataStream.readUTF();
      String str5 = dataStream.readUTF();
      if (!str.equals(str2)) {
         this.a(player, "The server received an incorrect access token (%s) from %s connection!", StringUtil.formatNullDelimited(str2), player.getName());
      } else {
         BackendUserManager.Session session = this.e.getSession(player.getUniqueId()).orElseThrow(() -> new NullPointerException("A user object is not exist!"));
         session.setAuthState(UserProfile.AuthState.valueOf(str3));
         session.setCaptchaCode(str4);
         session.setProfileJson(str5);
         this.a(player, session.getAuthState());
         this.b(player, session.getAuthState());
         this.c(player, session.getAuthState());
      }
   }

   private void a(Player player, String str, Object... values) {
      player.kickPlayer("An unexpected error occurred! Please join to the server again! If the error still occur, please contact with the staff!");
      this.d.warning(String.format(str, values));
      this.e.getSession(player.getUniqueId()).ifPresent(this.e::removeSession);
   }

   private void a(Player player, UserProfile.AuthState state) {
      if (this.f.isRestrictedMovement()) {
         player.setWalkSpeed(state.isAuthenticated() ? 0.2F : 0.0F);
         player.setFlySpeed(state.isAuthenticated() ? 0.1F : 0.0F);
      }
   }

   private void b(Player player, UserProfile.AuthState state) {
      if (this.f.isBlindnessEffect()) {
         if (state.isAuthenticated()) {
            player.removePotionEffect(PotionEffectType.BLINDNESS);
         } else {
            player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 50000, 1));
         }
      }
   }

   private void c(Player player, UserProfile.AuthState state) {
      int num = this.f.getCaptchaMapSlot();
      if (num >= 0) {
         PlayerInventory inventory2 = player.getInventory();
         ItemStack item = inventory2.getItem(num);
         if (state.equals(UserProfile.AuthState.UNREGISTERED)) {
            inventory2.setItem(num, this.g);
            inventory2.setHeldItemSlot(num);
         } else if (item != null && item.equals(this.g)) {
            inventory2.setItem(num, new ItemStack(Material.AIR));
         }
      }
   }
}
