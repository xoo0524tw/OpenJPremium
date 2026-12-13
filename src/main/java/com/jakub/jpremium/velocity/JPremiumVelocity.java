package com.jakub.jpremium.velocity;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.inject.Inject;
import com.jakub.jpremium.common.dependency.ClasspathAppender;
import com.jakub.jpremium.common.dependency.Dependency;
import com.jakub.jpremium.common.dependency.DependencyManager;
import com.jakub.jpremium.common.resolver.MojangProfileResolver;
import com.jakub.jpremium.common.storage.DatabaseCredentials;
import com.jakub.jpremium.common.storage.MariaDbConnectionFactory;
import com.jakub.jpremium.common.storage.MySqlConnectionFactory;
import com.jakub.jpremium.common.storage.PostgreSqlConnectionFactory;
import com.jakub.jpremium.common.storage.SqlUserRepository;
import com.jakub.jpremium.common.storage.SqliteConnectionFactory;
import com.jakub.jpremium.common.storage.StorageType;
import com.jakub.jpremium.common.storage.UserRepository;
import com.jakub.jpremium.common.user.UserManager;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import com.jakub.jpremium.common.util.SecurityCache;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import org.bstats.velocity.Metrics;
import org.bstats.velocity.Metrics.Factory;
import com.jakub.jpremium.proxy.api.JPremiumApi;
import com.jakub.jpremium.proxy.api.resolver.CustomResolverProvider;
import com.jakub.jpremium.proxy.api.resolver.Resolver;
import com.jakub.jpremium.velocity.command.player.ActivateSecondFactorCommand;
import com.jakub.jpremium.velocity.command.player.ChangeEmailAddressCommand;
import com.jakub.jpremium.velocity.command.player.ChangePasswordCommand;
import com.jakub.jpremium.velocity.command.player.ConfirmCommand;
import com.jakub.jpremium.velocity.command.player.ConfirmPasswordRecoveryCommand;
import com.jakub.jpremium.velocity.command.player.CrackedCommand;
import com.jakub.jpremium.velocity.command.player.CreatePasswordCommand;
import com.jakub.jpremium.velocity.command.player.DeactivateSecondFactorCommand;
import com.jakub.jpremium.velocity.command.player.DestroySessionCommand;
import com.jakub.jpremium.velocity.command.admin.ForceActivateSecondFactorCommand;
import com.jakub.jpremium.velocity.command.admin.ForceChangeEmailAddressCommand;
import com.jakub.jpremium.velocity.command.admin.ForceChangePasswordCommand;
import com.jakub.jpremium.velocity.command.admin.ForceConfirmPasswordRecoveryCommand;
import com.jakub.jpremium.velocity.command.admin.ForceCrackedCommand;
import com.jakub.jpremium.velocity.command.admin.ForceCreatePasswordCommand;
import com.jakub.jpremium.velocity.command.admin.ForceDeactivateSecondFactorCommand;
import com.jakub.jpremium.velocity.command.admin.ForceDestroySessionCommand;
import com.jakub.jpremium.velocity.command.admin.ForceLoginCommand;
import com.jakub.jpremium.velocity.command.admin.ForceMergePremiumUserProfileCommand;
import com.jakub.jpremium.velocity.command.admin.ForcePremiumCommand;
import com.jakub.jpremium.velocity.command.admin.ForcePurgeUserProfileCommand;
import com.jakub.jpremium.velocity.command.admin.ForceRegisterCommand;
import com.jakub.jpremium.velocity.command.admin.ForceRequestPasswordRecoveryCommand;
import com.jakub.jpremium.velocity.command.admin.ForceRequestSecondFactorCommand;
import com.jakub.jpremium.velocity.command.admin.ForceStartSessionCommand;
import com.jakub.jpremium.velocity.command.admin.ForceUnregisterCommand;
import com.jakub.jpremium.velocity.command.admin.ForceViewUserProfileCommand;
import com.jakub.jpremium.velocity.command.admin.ForceViewUserProfilesCommand;
import com.jakub.jpremium.velocity.command.JPremiumInfoCommand;
import com.jakub.jpremium.velocity.command.player.LoginCommand;
import com.jakub.jpremium.velocity.command.player.PremiumCommand;
import com.jakub.jpremium.velocity.command.player.RegisterCommand;
import com.jakub.jpremium.velocity.command.ReloadCommand;
import com.jakub.jpremium.velocity.command.player.RequestPasswordRecoveryCommand;
import com.jakub.jpremium.velocity.command.player.RequestSecondFactorCommand;
import com.jakub.jpremium.velocity.command.player.StartSessionCommand;
import com.jakub.jpremium.velocity.command.player.UnregisterCommand;
import com.jakub.jpremium.velocity.listener.VelocityChatListener;
import com.jakub.jpremium.velocity.listener.VelocityCommandListener;
import com.jakub.jpremium.velocity.listener.VelocityDisconnectListener;
import com.jakub.jpremium.velocity.listener.VelocityGameProfileListener;
import com.jakub.jpremium.velocity.listener.VelocityInitialServerListener;
import com.jakub.jpremium.velocity.listener.VelocityKickListener;
import com.jakub.jpremium.velocity.listener.VelocityLoginListener;
import com.jakub.jpremium.velocity.listener.VelocityPostLoginListener;
import com.jakub.jpremium.velocity.listener.VelocityPreLoginListener;
import com.jakub.jpremium.velocity.listener.VelocityServerPostConnectListener;
import com.jakub.jpremium.velocity.listener.VelocityServerPreConnectListener;
import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.event.EventManager;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.messages.ChannelIdentifier;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Plugin(
   id = "jpremium",
   name = "JPremium",
   version = "CLEARED-1.26.0",
   authors = "Jakubson",
   description = "A modern authentication plugin for Minecraft proxy servers.",
   url = "https://builtbybit.com/resources/jpremium.17227/"
)
public class JPremiumVelocity implements ClasspathAppender {
   public static final Path DATA_FOLDER = Paths.get("plugins/jpremium");
   private static final Path RESOURCES_PATH = Paths.get("resources/proxy");
   public static final ChannelIdentifier STATE_CHANNEL = MinecraftChannelIdentifier.create("jpremium", "state");
   private VelocityConfig config;
   private VelocityConfig messagesConfig;
   private VelocityMessageService messageService;
   private VelocityServerConnector serverConnector;
   private Resolver resolver;
   private GoogleAuthenticator googleAuthenticator;
   private VelocityLicenseChecker licenseChecker;
   private static VelocityApiImpl apiInstance;
   private final Logger logger;
   private final ProxyServer proxy;
   private final Factory metricsFactory;
   private ExecutorService executor;
   private Set<String> blockedPasswords;
   private String recoveryHtmlTemplate;
   private DependencyManager dependencyManager;
   private org.slf4j.Logger slf4jLogger;
   private DatabaseCredentials databaseCredentials;
   private UserRepository userRepository;
   private final UserManager userManager = new UserManager();

   public VelocityConfig getConfig() {
      return this.config;
   }

   public VelocityConfig getMessagesConfig() {
      return this.messagesConfig;
   }

   public VelocityMessageService getMessageService() {
      return this.messageService;
   }

   public VelocityServerConnector getServerConnector() {
      return this.serverConnector;
   }

   public Resolver getResolver() {
      return this.resolver;
   }

   public GoogleAuthenticator getGoogleAuthenticator() {
      return this.googleAuthenticator;
   }

   public ProxyServer getProxy() {
      return this.proxy;
   }

   public Logger getLogger() {
      return this.logger;
   }

   public Set<String> getBlockedPasswords() {
      return this.blockedPasswords;
   }

   public String getRecoveryHtmlTemplate() {
      return this.recoveryHtmlTemplate;
   }

   public DatabaseCredentials getDatabaseCredentials() {
      return this.databaseCredentials;
   }

   public UserRepository getUserRepository() {
      return this.userRepository;
   }

   public UserManager getUserManager() {
      return this.userManager;
   }

   public void runAsync(Runnable task) {
      this.executor.execute(task);
   }

   public void scheduleRepeating(Runnable task, long value, TimeUnit unit) {
      this.proxy.getScheduler().buildTask(this, task).delay(value, unit).repeat(value, unit).schedule();
   }

   public void scheduleDelayed(Runnable task, long value, TimeUnit unit) {
      this.proxy.getScheduler().buildTask(this, task).delay(value, unit).schedule();
   }

   public <T> void fireEventAsync(T t) {
      this.runAsync(() -> this.proxy.getEventManager().fireAndForget(t));
   }

   public String[] getCommandAliases(String str) {
      return this.config.getStringList(str.concat("CommandAliases")).toArray(new String[0]);
   }

   @Inject
   public JPremiumVelocity(Logger logger2, org.slf4j.Logger logger3, ProxyServer proxy2, Factory metricsFactory2) {
      this.slf4jLogger = logger3;
      this.logger = logger2;
      this.proxy = proxy2;
      this.metricsFactory = metricsFactory2;
   }

   @Subscribe
   public void a(ProxyInitializeEvent event2) {
      this.executor = Executors.newFixedThreadPool(
         Runtime.getRuntime().availableProcessors() + 1, new ThreadFactoryBuilder().setNameFormat("JPremium Async Task Executor #%d").build()
      );
      this.logger.info("JPremium is enabling...");

      try {
         this.licenseChecker = new VelocityLicenseChecker(this);
         if (!this.licenseChecker.a()) {
            return;
         }
      } catch (Throwable ex) {
         ex.printStackTrace();
      }

      try {
         this.dependencyManager = new DependencyManager(DATA_FOLDER, this.slf4jLogger, this);
         this.dependencyManager.initRelocator();
         this.dependencyManager.loadDependencies(EnumSet.of(Dependency.JAKARTA_MAIL, Dependency.JAKARTA_ACTIVATION, Dependency.CAFFEINE_CACHE));
         this.config = new VelocityConfig(this, "configuration.yml");
         this.messagesConfig = new VelocityConfig(this, "messages.yml");
         this.config.reload();
         this.messagesConfig.reload();
         if (!this.validateAccessToken()) {
            return;
         }

         this.databaseCredentials = this.a(this.config);
         this.userRepository = this.a(this.config, this.databaseCredentials);
         SecurityCache.init(this.config.getInt("recoveringPasswordDelay"), this.config.getInt("addressBanDuration"));
         if (this.config.getBoolean("useLegacyResolver") && this.config.getBoolean("useBackupServer")) {
            if (this.config.getBoolean("useBackupServer-IKnowWhatIamDoing")) {
               this.logger.warning("YOU ENABLED useBackupServer AND useBackupServer-IKnowWhatIamDoing OPTIONS, BUT THE BACKUP SERVER IS DEPRECATED!");
               this.logger.warning("YOU ENABLED IT AT YOUR OWN RISK! PREMIUM PLAYERS MAY BE DUPLICATED!");
            } else {
               this.logger.warning("* * * * * * * * * * * * * * * * * * *");
               this.logger.warning(" ");
               this.logger.warning(" YOU ENABLED useBackupServer OPTION, BUT IT'S DEPRECATED!");
               this.logger.warning(" IT IS HIGHLY RECOMMENDED TO DISABLE IT!");
               this.logger.warning(" IT WILL NOT WORK UNLESS YOU ADD A NEW OPTION (useBackupServer-IKnowWhatIamDoing: true) TO THE JPREMIUM CONFIGURATION");
               this.logger.warning(" ");
               this.logger.warning("* * * * * * * * * * * * * * * * * * *");
            }
         }

         this.loadBlockedPasswords();
         this.loadRecoveryTemplate();
         this.messageService = new VelocityMessageService(this);
         this.serverConnector = new VelocityServerConnector(this);
         this.resolver = CustomResolverProvider.getResolver().orElseGet(() -> {
            this.logger.info("Using the default resolver for fetching premium profiles.");
            return new MojangProfileResolver(CommonUtil.GSON);
         });
         this.googleAuthenticator = new GoogleAuthenticator();
         apiInstance = new VelocityApiImpl(this);
         JPremiumApi.setApp(apiInstance);
      } catch (Throwable ex2) {
         this.logger.severe("Could not load JPremium assets!");
         ex2.printStackTrace();
         this.proxy.shutdown();
         return;
      }

      EventManager eventManager = this.proxy.getEventManager();
      CommandManager commandManager = this.proxy.getCommandManager();
      eventManager.register(this, new VelocityPreLoginListener(this));
      eventManager.register(this, new VelocityLoginListener(this));
      eventManager.register(this, new VelocityPostLoginListener(this));
      eventManager.register(this, new VelocityGameProfileListener(this));
      eventManager.register(this, new VelocityChatListener(this));
      eventManager.register(this, new VelocityDisconnectListener(this));
      eventManager.register(this, new VelocityCommandListener(this));
      eventManager.register(this, new VelocityInitialServerListener(this));
      eventManager.register(this, new VelocityServerPreConnectListener(this));
      eventManager.register(this, new VelocityServerPostConnectListener(this));
      eventManager.register(this, new VelocityKickListener(this));
      new LoginCommand(this).register();
      new RegisterCommand(this).register();
      new UnregisterCommand(this).register();
      new PremiumCommand(this).register();
      new CrackedCommand(this).register();
      new StartSessionCommand(this).register();
      new DestroySessionCommand(this).register();
      new ChangePasswordCommand(this).register();
      new CreatePasswordCommand(this).register();
      new ChangeEmailAddressCommand(this).register();
      new ActivateSecondFactorCommand(this).register();
      new DeactivateSecondFactorCommand(this).register();
      new RequestPasswordRecoveryCommand(this).register();
      new ConfirmPasswordRecoveryCommand(this).register();
      new RequestSecondFactorCommand(this).register();
      if (this.config.getBoolean("riskyCommandsConfirmation")) {
         new ConfirmCommand(this).register();
      }

      new ForceLoginCommand(this).register();
      new ForceRegisterCommand(this).register();
      new ForceUnregisterCommand(this).register();
      new ForcePremiumCommand(this).register();
      new ForceCrackedCommand(this).register();
      new ForceStartSessionCommand(this).register();
      new ForceDestroySessionCommand(this).register();
      new ForceChangePasswordCommand(this).register();
      new ForceCreatePasswordCommand(this).register();
      new ForceChangeEmailAddressCommand(this).register();
      new ForceActivateSecondFactorCommand(this).register();
      new ForceDeactivateSecondFactorCommand(this).register();
      new ForceRequestPasswordRecoveryCommand(this).register();
      new ForceConfirmPasswordRecoveryCommand(this).register();
      new ForceRequestSecondFactorCommand(this).register();
      new ForceViewUserProfileCommand(this).register();
      new ForceViewUserProfilesCommand(this).register();
      new ForcePurgeUserProfileCommand(this).register();
      new ForceMergePremiumUserProfileCommand(this).register();
      commandManager.register("jreload", new ReloadCommand(this), new String[0]);
      commandManager.register("jpremium", new JPremiumInfoCommand(this), new String[]{"jvelocity"});
      this.proxy.getChannelRegistrar().register(new ChannelIdentifier[]{STATE_CHANNEL});
      Metrics metrics = this.metricsFactory.make(this, 24702);
      this.logger.info("JPremium has been enabled!");
   }

   @Subscribe
   public void a(ProxyShutdownEvent event2) {
      this.logger.info("JPremium is disabling...");
      if (this.userRepository != null) {
         this.userRepository.shutdown();
      }

      this.executor.shutdown();

      try {
         if (!this.executor.awaitTermination(800L, TimeUnit.MILLISECONDS)) {
            this.executor.shutdownNow();
         }
      } catch (InterruptedException ex) {
         this.executor.shutdownNow();
      }

      this.dependencyManager.closeIsolatedLoaders();
      this.logger.info("JPremium has been disabled!");
   }

   public boolean validateAccessToken() throws IOException {
      String str = this.config.getString("accessToken");
      if (str.equals("{{ACCESS_TOKEN}}")) {
         String str2 = CommonUtil.randomAlphanumeric(32);
         Path path = DATA_FOLDER.resolve("configuration.yml");
         String str3 = Files.readString(path);
         str3 = str3.replace("{{ACCESS_TOKEN}}", str2);
         Files.writeString(path, str3);
         this.config.reload();
         this.logger.severe("* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *");
         this.logger.severe("It seems it is your first time you have used JPremium and you have not configured it yet!");
         this.logger.severe("You need to install JPremium correctly so that your server can run!");
         this.logger.severe("Please follow this wiki page: https://github.com/Jakubson/JPremiumCleared/wiki#first-installation");
         this.logger.severe("If you have troubles with installation, you can contact with the author: https://www.spigotmc.org/conversations/add?to=Jakubson");
         this.logger.severe("* * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * * *");
         this.proxy.shutdown();
         return false;
      } else {
         return true;
      }
   }

   public void loadBlockedPasswords() throws IOException {
      this.blockedPasswords = Set.copyOf(Files.readAllLines(this.extractResource("passwords.txt")));
   }

   public void loadRecoveryTemplate() throws IOException {
      this.recoveryHtmlTemplate = Files.readString(this.extractResource("recovery.html"));
   }

   public Path extractResource(String str) throws IOException {
      Path path = RESOURCES_PATH.resolve(str);
      Path path2 = DATA_FOLDER.resolve(str);
      if (Files.notExists(path2)) {
         Files.createDirectories(path2.getParent());

         try (InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream(path.toString().replace("\\", "/"))) {
            if (inputStream == null) {
               throw new IOException(str + " does not exists!");
            }

            Files.copy(inputStream, path2);
         }
      }

      return path2;
   }

   public Player getPlayer(UserProfile user2) {
      return (Player)this.getProxy().getPlayer(user2.getUniqueId()).orElse(null);
   }

   private DatabaseCredentials a(VelocityConfig config2) {
      DatabaseCredentials credentials = new DatabaseCredentials();
      credentials.setAddress("%s:%d".formatted(config2.getString("storageHost"), config2.getInt("storagePort")));
      credentials.setUsername(config2.getString("storageUser"));
      credentials.setPassword(config2.getString("storagePassword"));
      credentials.setDatabase(config2.getString("storageDatabase"));
      credentials.setMaxPoolSize(config2.getInt("connectionPoolSize"));
      credentials.setMinIdle(config2.getInt("connectionPoolIdle"));
      credentials.setConnectionTimeout(config2.getInt("connectionPoolTimeout"));
      credentials.setMaxLifetime(config2.getInt("connectionPoolLifetime"));
      credentials.setKeepAliveTime(config2.getInt("connectionKeepAliveTime"));
      credentials.setProperties(
         config2.getStringList("storageProperties")
            .stream()
            .map(val -> val.split("="))
            .collect(Collectors.toMap(val -> (String)val[0], val -> (String)val[1]))
      );
      return credentials;
   }

   private UserRepository a(VelocityConfig config2, DatabaseCredentials credentials) throws Exception {
      StorageType storageType = config2.getEnumOrDefault(StorageType.class, "storageType", StorageType.MYSQL);

      SqlUserRepository sqlUserRepository = switch (storageType) {
         case SQLITE -> new SqlUserRepository(new SqliteConnectionFactory(DATA_FOLDER.resolve("database.db"), this.dependencyManager));
         case MYSQL -> {
            this.dependencyManager.loadDependencies(Set.of(Dependency.HIKARI_CP, Dependency.MYSQL_DRIVER));
            yield new SqlUserRepository(new MySqlConnectionFactory(credentials));
         }
         case MARIADB -> {
            this.dependencyManager.loadDependencies(Set.of(Dependency.HIKARI_CP, Dependency.MARIADB_DRIVER));
            yield new SqlUserRepository(new MariaDbConnectionFactory(credentials));
         }
         case POSTGRESQL -> {
            this.dependencyManager.loadDependencies(Set.of(Dependency.HIKARI_CP, Dependency.POSTGRESQL_DRIVER));
            yield new SqlUserRepository(new PostgreSqlConnectionFactory(credentials));
         }
      };
      sqlUserRepository.init();
      return sqlUserRepository;
   }

   @Override
   public void addJarToClasspath(Path path) {
      this.proxy.getPluginManager().addToClasspath(this, path);
   }
}
