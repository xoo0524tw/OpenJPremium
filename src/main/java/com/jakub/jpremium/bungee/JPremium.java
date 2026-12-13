package com.jakub.jpremium.bungee;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.jakub.jpremium.bungee.command.player.ActivateSecondFactorCommand;
import com.jakub.jpremium.bungee.command.player.ChangeEmailAddressCommand;
import com.jakub.jpremium.bungee.command.player.ChangePasswordCommand;
import com.jakub.jpremium.bungee.command.player.ConfirmCommand;
import com.jakub.jpremium.bungee.command.player.ConfirmPasswordRecoveryCommand;
import com.jakub.jpremium.bungee.command.player.CrackedCommand;
import com.jakub.jpremium.bungee.command.player.CreatePasswordCommand;
import com.jakub.jpremium.bungee.command.player.DeactivateSecondFactorCommand;
import com.jakub.jpremium.bungee.command.player.DestroySessionCommand;
import com.jakub.jpremium.bungee.command.admin.ForceActivateSecondFactorCommand;
import com.jakub.jpremium.bungee.command.admin.ForceChangeEmailAddressCommand;
import com.jakub.jpremium.bungee.command.admin.ForceChangePasswordCommand;
import com.jakub.jpremium.bungee.command.admin.ForceConfirmPasswordRecoveryCommand;
import com.jakub.jpremium.bungee.command.admin.ForceCrackedCommand;
import com.jakub.jpremium.bungee.command.admin.ForceCreatePasswordCommand;
import com.jakub.jpremium.bungee.command.admin.ForceDeactivateSecondFactorCommand;
import com.jakub.jpremium.bungee.command.admin.ForceDestroySessionCommand;
import com.jakub.jpremium.bungee.command.admin.ForceLoginCommand;
import com.jakub.jpremium.bungee.command.admin.ForceMergePremiumUserProfileCommand;
import com.jakub.jpremium.bungee.command.admin.ForcePremiumCommand;
import com.jakub.jpremium.bungee.command.admin.ForcePurgeUserProfileCommand;
import com.jakub.jpremium.bungee.command.admin.ForceRegisterCommand;
import com.jakub.jpremium.bungee.command.admin.ForceRequestPasswordRecoveryCommand;
import com.jakub.jpremium.bungee.command.admin.ForceRequestSecondFactorCommand;
import com.jakub.jpremium.bungee.command.admin.ForceStartSessionCommand;
import com.jakub.jpremium.bungee.command.admin.ForceUnregisterCommand;
import com.jakub.jpremium.bungee.command.admin.ForceViewUserProfileCommand;
import com.jakub.jpremium.bungee.command.admin.ForceViewUserProfilesCommand;
import com.jakub.jpremium.bungee.command.JPremiumInfoCommand;
import com.jakub.jpremium.bungee.command.player.LoginCommand;
import com.jakub.jpremium.bungee.command.player.PremiumCommand;
import com.jakub.jpremium.bungee.command.player.RegisterCommand;
import com.jakub.jpremium.bungee.command.ReloadCommand;
import com.jakub.jpremium.bungee.command.player.RequestPasswordRecoveryCommand;
import com.jakub.jpremium.bungee.command.player.RequestSecondFactorCommand;
import com.jakub.jpremium.bungee.command.player.StartSessionCommand;
import com.jakub.jpremium.bungee.command.player.UnregisterCommand;
import com.jakub.jpremium.bungee.listener.BungeeChatListener;
import com.jakub.jpremium.bungee.listener.BungeeDisconnectListener;
import com.jakub.jpremium.bungee.listener.BungeeLoginListener;
import com.jakub.jpremium.bungee.listener.BungeePostLoginListener;
import com.jakub.jpremium.bungee.listener.BungeePreLoginListener;
import com.jakub.jpremium.bungee.listener.BungeeServerConnectListener;
import com.jakub.jpremium.bungee.listener.BungeeServerConnectedListener;
import com.jakub.jpremium.bungee.listener.BungeeServerKickListener;
import com.jakub.jpremium.bungee.listener.BungeeTabCompleteListener;
import com.jakub.jpremium.common.dependency.ClasspathAppender;
import com.jakub.jpremium.common.dependency.Dependency;
import com.jakub.jpremium.common.dependency.DependencyManager;
import com.jakub.jpremium.common.dependency.UrlClassLoaderInjector;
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
import org.bstats.bungeecord.Metrics;
import com.jakub.jpremium.proxy.api.JPremiumApi;
import com.jakub.jpremium.proxy.api.resolver.CustomResolverProvider;
import com.jakub.jpremium.proxy.api.resolver.Resolver;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.EnumSet;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Event;
import net.md_5.bungee.api.plugin.Plugin;
import net.md_5.bungee.api.plugin.PluginManager;
import net.md_5.bungee.api.scheduler.TaskScheduler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JPremium extends Plugin implements ClasspathAppender {
   private static final Logger SLF4J_LOGGER = LoggerFactory.getLogger(JPremium.class);
   public static final Path DATA_FOLDER = Paths.get("plugins/JPremium");
   private static final Path RESOURCES_PATH = Paths.get("resources/proxy");
   private BungeeConfig config;
   private BungeeConfig messagesConfig;
   private BungeeMessageService messageService;
   private BungeeServerConnector serverConnector;
   private Resolver resolver;
   private GoogleAuthenticator googleAuthenticator;
   private BungeeLicenseChecker licenseChecker;
   private static BungeeApiImpl apiInstance;
   private java.util.logging.Logger logger;
   private ProxyServer proxy;
   private PluginManager pluginManager;
   private TaskScheduler scheduler;
   private ExecutorService executor;
   private Set<String> blockedPasswords;
   private String recoveryHtmlTemplate;
   private DependencyManager dependencyManager;
   private DatabaseCredentials databaseCredentials;
   private UserRepository userRepository;
   private final UserManager userManager = new UserManager();
   private UrlClassLoaderInjector classLoaderInjector;

   public BungeeConfig getConfig() {
      return this.config;
   }

   public BungeeConfig getMessagesConfig() {
      return this.messagesConfig;
   }

   public BungeeMessageService getMessageService() {
      return this.messageService;
   }

   public BungeeServerConnector getServerConnector() {
      return this.serverConnector;
   }

   public Resolver getResolver() {
      return this.resolver;
   }

   public GoogleAuthenticator getGoogleAuthenticator() {
      return this.googleAuthenticator;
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
      this.scheduler.schedule(this, task, value, value, unit);
   }

   public void scheduleDelayed(Runnable task, long value, TimeUnit unit) {
      this.scheduler.schedule(this, task, value, unit);
   }

   public <T extends Event> void callEventAsync(T t) {
      this.runAsync(() -> this.pluginManager.callEvent(t));
   }

   public String[] getCommandAliases(String str) {
      return this.config.getStringList(str.concat("CommandAliases")).toArray(new String[0]);
   }

   public void onEnable() {
      this.logger = this.getLogger();
      this.proxy = this.getProxy();
      this.pluginManager = this.proxy.getPluginManager();
      this.scheduler = this.proxy.getScheduler();
      this.executor = Executors.newFixedThreadPool(
         Runtime.getRuntime().availableProcessors() + 1, new ThreadFactoryBuilder().setNameFormat("JPremium Async Task Executor #%d").build()
      );
      this.logger.info("JPremium is enabling...");

      try {
         this.licenseChecker = new BungeeLicenseChecker(this);
         if (!this.licenseChecker.a()) {
            return;
         }
      } catch (Throwable ex) {
         ex.printStackTrace();
      }

      try {
         this.classLoaderInjector = UrlClassLoaderInjector.create((URLClassLoader)this.getClass().getClassLoader());
         this.dependencyManager = new DependencyManager(DATA_FOLDER, SLF4J_LOGGER, this);
         this.dependencyManager.initRelocator();
         this.dependencyManager.loadDependencies(EnumSet.of(Dependency.JAKARTA_MAIL, Dependency.JAKARTA_ACTIVATION, Dependency.CAFFEINE_CACHE));
         this.config = new BungeeConfig(this, "configuration.yml");
         this.messagesConfig = new BungeeConfig(this, "messages.yml");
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
         this.messageService = new BungeeMessageService(this);
         this.serverConnector = new BungeeServerConnector(this);
         this.resolver = CustomResolverProvider.getResolver().orElseGet(() -> {
            this.logger.info("Using the default resolver for fetching premium profiles.");
            return new MojangProfileResolver(CommonUtil.GSON);
         });
         this.googleAuthenticator = new GoogleAuthenticator();
         apiInstance = new BungeeApiImpl(this);
         JPremiumApi.setApp(apiInstance);
      } catch (Throwable ex2) {
         this.logger.severe("Could not load JPremium assets!");
         ex2.printStackTrace();
         this.proxy.stop();
         return;
      }

      if (this.pluginManager.getPlugin("BungeeGuard") != null) {
         this.logger.info("BungeeGuard detected! JPremium won't add the access token to the player's handshake!");
      } else if (this.config.getBoolean("accessTokenDisabled")) {
         this.logger.info("The 'accessTokenDisabled' option is enabled! JPremium won't add the access token to the player's handshake!");
      }

      this.pluginManager.registerListener(this, new BungeePreLoginListener(this));
      this.pluginManager.registerListener(this, new BungeeLoginListener(this));
      this.pluginManager.registerListener(this, new BungeePostLoginListener(this));
      this.pluginManager.registerListener(this, new BungeeDisconnectListener(this));
      this.pluginManager.registerListener(this, new BungeeServerConnectListener(this));
      this.pluginManager.registerListener(this, new BungeeServerConnectedListener(this));
      this.pluginManager.registerListener(this, new BungeeServerKickListener(this));
      this.pluginManager.registerListener(this, new BungeeChatListener(this));
      this.pluginManager.registerListener(this, new BungeeTabCompleteListener(this));
      this.pluginManager.registerCommand(this, new LoginCommand(this));
      this.pluginManager.registerCommand(this, new RegisterCommand(this));
      this.pluginManager.registerCommand(this, new UnregisterCommand(this));
      this.pluginManager.registerCommand(this, new ChangePasswordCommand(this));
      this.pluginManager.registerCommand(this, new CreatePasswordCommand(this));
      this.pluginManager.registerCommand(this, new PremiumCommand(this));
      this.pluginManager.registerCommand(this, new CrackedCommand(this));
      this.pluginManager.registerCommand(this, new StartSessionCommand(this));
      this.pluginManager.registerCommand(this, new DestroySessionCommand(this));
      this.pluginManager.registerCommand(this, new ChangeEmailAddressCommand(this));
      this.pluginManager.registerCommand(this, new RequestPasswordRecoveryCommand(this));
      this.pluginManager.registerCommand(this, new ConfirmPasswordRecoveryCommand(this));
      this.pluginManager.registerCommand(this, new ActivateSecondFactorCommand(this));
      this.pluginManager.registerCommand(this, new DeactivateSecondFactorCommand(this));
      this.pluginManager.registerCommand(this, new RequestSecondFactorCommand(this));
      if (this.config.getBoolean("riskyCommandsConfirmation")) {
         this.pluginManager.registerCommand(this, new ConfirmCommand(this));
      }

      this.pluginManager.registerCommand(this, new ForceLoginCommand(this));
      this.pluginManager.registerCommand(this, new ForceRegisterCommand(this));
      this.pluginManager.registerCommand(this, new ForceUnregisterCommand(this));
      this.pluginManager.registerCommand(this, new ForceChangePasswordCommand(this));
      this.pluginManager.registerCommand(this, new ForceCreatePasswordCommand(this));
      this.pluginManager.registerCommand(this, new ForcePremiumCommand(this));
      this.pluginManager.registerCommand(this, new ForceCrackedCommand(this));
      this.pluginManager.registerCommand(this, new ForceStartSessionCommand(this));
      this.pluginManager.registerCommand(this, new ForceDestroySessionCommand(this));
      this.pluginManager.registerCommand(this, new ForceChangeEmailAddressCommand(this));
      this.pluginManager.registerCommand(this, new ForceRequestPasswordRecoveryCommand(this));
      this.pluginManager.registerCommand(this, new ForceConfirmPasswordRecoveryCommand(this));
      this.pluginManager.registerCommand(this, new ForceRequestSecondFactorCommand(this));
      this.pluginManager.registerCommand(this, new ForceActivateSecondFactorCommand(this));
      this.pluginManager.registerCommand(this, new ForceDeactivateSecondFactorCommand(this));
      this.pluginManager.registerCommand(this, new ForceViewUserProfileCommand(this));
      this.pluginManager.registerCommand(this, new ForceViewUserProfilesCommand(this));
      this.pluginManager.registerCommand(this, new ForcePurgeUserProfileCommand(this));
      this.pluginManager.registerCommand(this, new ForceMergePremiumUserProfileCommand(this));
      this.pluginManager.registerCommand(this, new ReloadCommand(this));
      this.pluginManager.registerCommand(this, new JPremiumInfoCommand(this));
      this.proxy.registerChannel("jpremium:state");
      new Metrics(this, 7905);
      this.logger.info("JPremium has been enabled!");
   }

   public void onDisable() {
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
         this.proxy.stop();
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
         Files.copy(this.getResourceAsStream(path.toString().replace("\\", "/")), path2);
      }

      return path2;
   }

   public ProxiedPlayer getPlayer(UserProfile user2) {
      return this.proxy.getPlayer(user2.getUniqueId());
   }

   private DatabaseCredentials a(BungeeConfig config2) {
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

   private UserRepository a(BungeeConfig config2, DatabaseCredentials credentials) throws Exception {
      StorageType storageType = config2.getEnumOrDefault(StorageType.class, "storageType", StorageType.MYSQL);

      SqlUserRepository sqlUserRepository = switch (storageType) {
         case SQLITE -> new SqlUserRepository(new SqliteConnectionFactory(DATA_FOLDER.resolve("database.db"), this.dependencyManager));
         case MYSQL -> {
            this.dependencyManager.loadDependencies(EnumSet.of(Dependency.HIKARI_CP, Dependency.MYSQL_DRIVER));
            yield new SqlUserRepository(new MySqlConnectionFactory(credentials));
         }
         case MARIADB -> {
            this.dependencyManager.loadDependencies(EnumSet.of(Dependency.HIKARI_CP, Dependency.MARIADB_DRIVER));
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
      try {
         this.classLoaderInjector.addUrl(path.toUri().toURL());
      } catch (MalformedURLException ex) {
         throw new RuntimeException(ex);
      }
   }
}
