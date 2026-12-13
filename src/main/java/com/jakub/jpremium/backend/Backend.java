package com.jakub.jpremium.backend;

import com.jakub.jpremium.backend.feature.CaptchaMapRenderer;
import com.jakub.jpremium.backend.feature.PlaceholderHook;
import com.jakub.jpremium.backend.feature.StatePluginMessageListener;
import com.jakub.jpremium.backend.handshake.PaperHandshakeListener;
import com.jakub.jpremium.backend.handshake.ProtocolLibHandshakeListener;
import com.jakub.jpremium.backend.listener.BackendPlayerListener;
import com.jakub.jpremium.backend.listener.InteractionRestrictionListeners;
import com.jakub.jpremium.backend.listener.MovementRestrictionListener;

import com.jakub.jpremium.common.util.StringUtil;
import java.util.logging.Logger;
import org.bukkit.Server;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;

public class Backend extends JavaPlugin {
   private Logger logger;
   private Server server;
   private Messenger messenger;
   private PluginManager pluginManager;
   private BackendUserManager userManager;
   private BackendConfig config;

   public void onLoad() {
      this.logger = this.getLogger();
      this.server = this.getServer();
      this.messenger = this.getServer().getMessenger();
      this.pluginManager = this.getServer().getPluginManager();
   }

   public void onEnable() {
      try {
         this.userManager = new BackendUserManager();
         this.config = new BackendConfig();
         this.registerHandshakeListeners();
         this.registerRestrictionListeners();
         this.registerStateChannelAndCaptcha();
         PlaceholderHook.registerIfEnabled(this, this.userManager);
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   private void registerHandshakeListeners() {
      if (this.isVelocityModernMode()) {
         this.logger.info("The Velocity modern mode detected! JPremium won't register any handshake listeners!");
      } else if (this.pluginManager.isPluginEnabled("BungeeGuard")) {
         this.logger.info("BungeeGuard detected! JPremium won't register any handshake listeners!");
      } else if (this.config.isAccessTokenDisabled()) {
         this.logger.info("The 'accessTokenDisabled' option is enabled! JPremium won't register any handshake listeners!");
      } else if (this.hasPaperHandshakeEvent()) {
         PaperHandshakeListener.register(this, this.logger, this.config);
         this.logger.info("JPremium will use Paper's handshake listener!");
      } else if (this.hasProtocolLib()) {
         ProtocolLibHandshakeListener.register(this, this.logger, this.config);
         this.logger.info("JPremium will use use ProtocolLib's handshake listener!");
      } else {
         this.logger.severe("Your server does not support any player's handshake listeners! The server will shut down now!");
         this.logger.severe("If your server is using version 1.9.4 or newer, please upgrade to PaperSpigot - https://papermc.io");
         this.logger.severe("If your server is using version 1.9.2 or older, please install ProtocolLib - https://www.spigotmc.org/resources/1997/");
         this.server.shutdown();
      }
   }

   private void registerRestrictionListeners() {
      if (this.config.isRestrictedMovement()) {
         this.pluginManager.registerEvents(new MovementRestrictionListener(this.userManager), this);
      }

      if (this.config.isRestrictedInteractions()) {
         this.pluginManager.registerEvents(new InteractionRestrictionListeners.BasicInteractions(this.userManager), this);
         if (this.hasOffHandSwapEvent()) {
            this.pluginManager.registerEvents(new InteractionRestrictionListeners.OffHandInteractions(this.userManager), this);
         }
      }
   }

   private void registerStateChannelAndCaptcha() throws ReflectiveOperationException {
      CaptchaMapRenderer captchaMapRenderer = new CaptchaMapRenderer(this.userManager, this.config);
      StatePluginMessageListener statePluginMessageListener = new StatePluginMessageListener(this.logger, this.userManager, this.config, captchaMapRenderer.getMapItem());
      BackendPlayerListener backendPlayerListener = new BackendPlayerListener(this.userManager, this.config, captchaMapRenderer.getMapItem());
      this.pluginManager.registerEvents(backendPlayerListener, this);
      this.messenger.registerIncomingPluginChannel(this, "jpremium:state", statePluginMessageListener);
      if (this.config.getCaptchaMapSlot() >= 0) {
         captchaMapRenderer.registerRenderer();
      }
   }

   private boolean isVelocityModernMode() {
      try {
         return this.getServer().spigot().getPaperConfig().getBoolean("proxies.velocity.enabled");
      } catch (Throwable ex) {
         return false;
      }
   }

   private boolean hasPaperHandshakeEvent() {
      return StringUtil.isClassPresent("com.destroystokyo.paper.event.player.PlayerHandshakeEvent");
   }

   private boolean hasProtocolLib() {
      return StringUtil.isClassPresent("com.comphenix.protocol.ProtocolLibrary");
   }

   public boolean hasOffHandSwapEvent() {
      return StringUtil.isClassPresent("org.bukkit.event.player.PlayerSwapHandItemsEvent");
   }
}
