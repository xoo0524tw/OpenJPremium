package com.jakub.jpremium.backend.feature;

import com.jakub.jpremium.backend.BackendConfig;
import com.jakub.jpremium.backend.BackendUserManager;

import java.awt.image.BufferedImage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.MapMeta;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.bukkit.map.MinecraftFont;

public class CaptchaMapRenderer extends MapRenderer {
   private static final short a = 0;
   private final BackendUserManager b;
   private final BackendConfig c;
   private final Material d;
   private final ItemStack e;
   private final boolean f;

   public ItemStack getMapItem() {
      return this.e;
   }

   public CaptchaMapRenderer(BackendUserManager userManager, BackendConfig config) throws ReflectiveOperationException {
      super(true);
      this.b = userManager;
      this.c = config;
      this.f = this.e();
      this.d = this.d();
      this.e = this.c();
   }

   public void render(MapView mapView, MapCanvas canvas, Player player) {
      BackendUserManager.Session session = this.b.getSession(player.getUniqueId()).orElseThrow(() -> new NullPointerException("A user object is not exist!"));
      if (session.hasCaptchaCode() && !session.isCaptchaRendered()) {
         BufferedImage image2 = this.c.getCaptchaImage();
         String str = this.c.getCaptchaMessage().replace("%captcha_code%", session.getCaptchaCode());
         int num = (128 - image2.getWidth()) / 2;
         int num2 = (100 - image2.getHeight()) / 2 + 23;
         int num3 = (128 - MinecraftFont.Font.getWidth(str)) / 2;

         for (int i = 0; i < 128; i++) {
            for (int i2 = 0; i2 < 128; i2++) {
               canvas.setPixelColor(i, i2, null);
            }
         }

         canvas.drawText(num3, 8, MinecraftFont.Font, str);
         canvas.drawImage(num, num2, image2);
         session.setCaptchaRendered(true);
      }
   }

   public void registerRenderer() throws ReflectiveOperationException {
      MapView mapView = (MapView)Bukkit.getServer().getClass().getMethod("getMap", this.f ? short.class : int.class).invoke(Bukkit.getServer(), (short)0);
      if (mapView == null) {
         mapView = Bukkit.createMap((World)Bukkit.getWorlds().get(0));
      }

      mapView.getRenderers().forEach(mapView::removeRenderer);
      mapView.addRenderer(this);
   }

   private ItemStack c() throws ReflectiveOperationException {
      ItemStack item = new ItemStack(this.d);
      MapMeta meta2 = (MapMeta)item.getItemMeta();
      if (this.f) {
         ItemStack.class.getMethod("setDurability", short.class).invoke(item, (short)0);
      } else {
         MapMeta.class.getMethod("setMapId", int.class).invoke(meta2, (short)0);
      }

      item.setItemMeta(meta2);
      return item;
   }

   private Material d() {
      return this.f ? Material.MAP : Material.FILLED_MAP;
   }

   private boolean e() {
      return Integer.parseInt(Bukkit.getServer().getBukkitVersion().split("\\.")[1].split("\\.")[0].split("-")[0]) < 13;
   }
}
