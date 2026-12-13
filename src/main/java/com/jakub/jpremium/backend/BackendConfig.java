package com.jakub.jpremium.backend;

import com.jakub.jpremium.common.util.BackendTextUtil;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class BackendConfig {
   private static final Path a = Paths.get("resources/backend");
   private static final Path b = Paths.get("plugins/JPremium");
   private static final Path c = Paths.get("configuration.yml");
   private static final Path d = Paths.get("image.png");
   private BufferedImage captchaImage;
   private String accessToken;
   private String spawnLocation;
   private String captchaMessage;
   private String disconnectionMessage;
   private boolean accessTokenDisabled;
   private boolean restrictedMovement;
   private boolean restrictedInteractions;
   private boolean blindnessEffect;
   private int captchaMapSlot;

   public BufferedImage getCaptchaImage() {
      return this.captchaImage;
   }

   public String getAccessToken() {
      return this.accessToken;
   }

   public String getSpawnLocation() {
      return this.spawnLocation;
   }

   public String getCaptchaMessage() {
      return this.captchaMessage;
   }

   public String getDisconnectionMessage() {
      return this.disconnectionMessage;
   }

   public boolean isAccessTokenDisabled() {
      return this.accessTokenDisabled;
   }

   public boolean isRestrictedMovement() {
      return this.restrictedMovement;
   }

   public boolean isRestrictedInteractions() {
      return this.restrictedInteractions;
   }

   public boolean isBlindnessEffect() {
      return this.blindnessEffect;
   }

   public int getCaptchaMapSlot() {
      return this.captchaMapSlot;
   }

   public BackendConfig() throws IOException {
      this.extractDefaults();
      this.loadValues();
   }

   private void extractDefaults() throws IOException {
      Path path = b.resolve(c);
      Path path2 = b.resolve(d);
      if (Files.notExists(b)) {
         Files.createDirectory(b);
      }

      if (Files.notExists(path)) {
         Files.copy(this.openResource(c), path);
      }

      if (Files.notExists(path2)) {
         Files.copy(this.openResource(d), path2);
      }
   }

   private InputStream openResource(Path path) {
      return this.getClass().getClassLoader().getResourceAsStream(a.resolve(path).toString().replace("\\", "/"));
   }

   private FileConfiguration loadYaml() {
      return YamlConfiguration.loadConfiguration(b.resolve(c).toFile());
   }

   private void loadValues() throws IOException {
      FileConfiguration config = this.loadYaml();
      this.captchaImage = ImageIO.read(b.resolve(d).toFile());
      this.accessToken = config.getString("accessToken", "");
      this.spawnLocation = config.getString("spawnLocation", "");
      this.captchaMessage = BackendTextUtil.sanitizeCaptchaText(config.getString("captchaMessage", "Your captcha is %captcha_code%"));
      this.disconnectionMessage = BackendTextUtil.colorize(
         config.getString("disconnectionMessage", "&8[&c&l»&8] &7Please join to the server via &amc.example.com&7!")
      );
      this.accessTokenDisabled = config.getBoolean("accessTokenDisabled", false);
      this.restrictedMovement = config.getBoolean("restrictedMovement", true);
      this.restrictedInteractions = config.getBoolean("restrictedInteractions", true);
      this.blindnessEffect = config.getBoolean("blindnessEffect", true);
      this.captchaMapSlot = BackendTextUtil.clampHotbarSlot(config.getInt("captchaMapSlot", 0));
   }
}
