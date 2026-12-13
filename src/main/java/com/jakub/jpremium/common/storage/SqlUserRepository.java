package com.jakub.jpremium.common.storage;

import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.common.util.CommonUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class SqlUserRepository implements UserRepository {
   private static final String a = "SELECT * FROM user_profiles WHERE uniqueId = ?";
   private static final String b = "SELECT * FROM user_profiles WHERE premiumId = ?";
   private static final String c = "SELECT * FROM user_profiles WHERE lastNickname = ?";
   private static final String d = "SELECT * FROM user_profiles WHERE lastAddress = ? OR firstAddress = ?";
   private static final String e = "DELETE FROM user_profiles WHERE uniqueId = ?";
   private static final String f = "INSERT INTO user_profiles (lastNickname, mailAddress, hashedPassword, verificationToken, lastServer, lastAddress, firstAddress, sessionExpire, lastSeen, firstSeen, premiumId, uniqueId) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
   private static final String g = "UPDATE user_profiles SET lastNickname = ?, mailAddress = ?, hashedPassword = ?, verificationToken = ?, lastServer = ?, lastAddress = ?, firstAddress = ?, sessionExpire = ?, lastSeen = ?, firstSeen = ?, premiumId = ? WHERE uniqueId = ?";
   private static final Map<Class<?>, String> h = Map.of(
      SqliteConnectionFactory.class,
      "CREATE TABLE IF NOT EXISTS user_profiles(uniqueId TEXT NOT NULL, premiumId TEXT, lastNickname TEXT COLLATE NOCASE, hashedPassword TEXT, verificationToken TEXT, mailAddress TEXT, sessionExpire DATETIME, lastServer TEXT, lastAddress TEXT, lastSeen DATETIME, firstAddress TEXT, firstSeen DATETIME, PRIMARY KEY (uniqueId), UNIQUE (premiumId), UNIQUE(lastNickname));",
      MySqlConnectionFactory.class,
      "CREATE TABLE IF NOT EXISTS user_profiles(uniqueId VARCHAR(32) NOT NULL, premiumId VARCHAR(32), lastNickname VARCHAR(16), hashedPassword VARCHAR(256), verificationToken VARCHAR(32), mailAddress VARCHAR(128), sessionExpire TIMESTAMP NULL DEFAULT NULL, lastServer VARCHAR(32), lastAddress VARCHAR(40), lastSeen TIMESTAMP NULL DEFAULT NULL, firstAddress VARCHAR(40), firstSeen TIMESTAMP NULL DEFAULT NULL, PRIMARY KEY (uniqueId), UNIQUE (premiumId), UNIQUE(lastNickname))",
      MariaDbConnectionFactory.class,
      "CREATE TABLE IF NOT EXISTS user_profiles(uniqueId VARCHAR(32) NOT NULL, premiumId VARCHAR(32), lastNickname VARCHAR(16), hashedPassword VARCHAR(256), verificationToken VARCHAR(32), mailAddress VARCHAR(128), sessionExpire TIMESTAMP NULL DEFAULT NULL, lastServer VARCHAR(32), lastAddress VARCHAR(40), lastSeen TIMESTAMP NULL DEFAULT NULL, firstAddress VARCHAR(40), firstSeen TIMESTAMP NULL DEFAULT NULL, PRIMARY KEY (uniqueId), UNIQUE (premiumId), UNIQUE(lastNickname))"
   );
   private final ConnectionFactory connectionFactory;

   public SqlUserRepository(ConnectionFactory connectionFactory2) {
      this.connectionFactory = Objects.requireNonNull(connectionFactory2, "connectionFactory");
   }

   @Override
   public Optional<UserProfile> findByUniqueId(UUID uniqueId) {
      return this.querySingle("SELECT * FROM user_profiles WHERE uniqueId = ?", CommonUtil.uuidToString(uniqueId));
   }

   @Override
   public Optional<UserProfile> findByPremiumId(UUID uniqueId) {
      return this.querySingle("SELECT * FROM user_profiles WHERE premiumId = ?", CommonUtil.uuidToString(uniqueId));
   }

   @Override
   public Optional<UserProfile> findByNickname(String str) {
      return this.querySingle("SELECT * FROM user_profiles WHERE lastNickname = ?", str);
   }

   private Optional<UserProfile> querySingle(String str, String str2) {
      try (
         Connection connection = this.connectionFactory.getConnection();
         PreparedStatement statement = connection.prepareStatement(str);
      ) {
         statement.setString(1, str2);

         try (ResultSet resultSet = statement.executeQuery()) {
            return resultSet.next() ? Optional.of(this.mapResultSet(resultSet)) : Optional.empty();
         }
      } catch (SQLException ex) {
         throw new RuntimeException(ex);
      }
   }

   private UserProfile mapResultSet(ResultSet resultSet) throws SQLException {
      UserProfile user2 = new UserProfile();
      user2.setUniqueId(CommonUtil.uuidFromString(resultSet.getString("uniqueId")));
      user2.setPremiumId(CommonUtil.uuidFromString(resultSet.getString("premiumId")));
      user2.setLastNickname(resultSet.getString("lastNickname"));
      user2.setEmailAddress(resultSet.getString("mailAddress"));
      user2.setHashedPassword(resultSet.getString("hashedPassword"));
      user2.setVerificationToken(resultSet.getString("verificationToken"));
      user2.setSessionExpires(CommonUtil.timestampToInstant(resultSet.getTimestamp("sessionExpire")));
      user2.setLastServer(resultSet.getString("lastServer"));
      user2.setLastAddress(resultSet.getString("lastAddress"));
      user2.setLastSeen(CommonUtil.timestampToInstant(resultSet.getTimestamp("lastSeen")));
      user2.setFirstAddress(resultSet.getString("firstAddress"));
      user2.setFirstSeen(CommonUtil.timestampToInstant(resultSet.getTimestamp("firstSeen")));
      return user2;
   }

   @Override
   public Collection<UserProfile> findByAddress(String str) {
      try (
         Connection connection = this.connectionFactory.getConnection();
         PreparedStatement statement = connection.prepareStatement("SELECT * FROM user_profiles WHERE lastAddress = ? OR firstAddress = ?");
      ) {
         statement.setString(1, str);
         statement.setString(2, str);

         try (ResultSet resultSet = statement.executeQuery()) {
            LinkedList linkedList = new LinkedList();

            while (resultSet.next()) {
               linkedList.add(this.mapResultSet(resultSet));
            }

            return Collections.unmodifiableCollection(linkedList);
         }
      } catch (SQLException ex) {
         throw new RuntimeException(ex);
      }
   }

   @Override
   public void insertUser(UserProfile user2) {
      this.saveUser(
         "INSERT INTO user_profiles (lastNickname, mailAddress, hashedPassword, verificationToken, lastServer, lastAddress, firstAddress, sessionExpire, lastSeen, firstSeen, premiumId, uniqueId) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
         user2
      );
   }

   @Override
   public void updateUser(UserProfile user2) {
      this.saveUser(
         "UPDATE user_profiles SET lastNickname = ?, mailAddress = ?, hashedPassword = ?, verificationToken = ?, lastServer = ?, lastAddress = ?, firstAddress = ?, sessionExpire = ?, lastSeen = ?, firstSeen = ?, premiumId = ? WHERE uniqueId = ?",
         user2
      );
   }

   private void saveUser(String str, UserProfile user2) {
      try (
         Connection connection = this.connectionFactory.getConnection();
         PreparedStatement statement = connection.prepareStatement(str);
      ) {
         statement.setString(1, user2.getLastNickname());
         statement.setString(2, user2.getEmailAddress());
         statement.setString(3, user2.getHashedPassword());
         statement.setString(4, user2.getVerificationToken());
         statement.setString(5, user2.getLastServer());
         statement.setString(6, user2.getLastAddress());
         statement.setString(7, user2.getFirstAddress());
         statement.setTimestamp(8, CommonUtil.instantToTimestamp(user2.getSessionExpires()));
         statement.setTimestamp(9, CommonUtil.instantToTimestamp(user2.getLastSeen()));
         statement.setTimestamp(10, CommonUtil.instantToTimestamp(user2.getFirstSeen()));
         statement.setString(11, CommonUtil.uuidToString(user2.getPremiumId()));
         statement.setString(12, CommonUtil.uuidToString(user2.getUniqueId()));
         statement.executeUpdate();
      } catch (SQLException ex) {
         throw new RuntimeException(ex);
      }
   }

   @Override
   public void deleteUser(UserProfile user2) {
      try (
         Connection connection = this.connectionFactory.getConnection();
         PreparedStatement statement = connection.prepareStatement("DELETE FROM user_profiles WHERE uniqueId = ?");
      ) {
         statement.setString(1, CommonUtil.uuidToString(user2.getUniqueId()));
         statement.executeUpdate();
      } catch (SQLException ex) {
         throw new RuntimeException(ex);
      }
   }

   @Override
   public void init() {
      try {
         this.connectionFactory.init();

         try (
            Connection connection = this.connectionFactory.getConnection();
            Statement statement = connection.createStatement();
         ) {
            statement.executeUpdate(h.get(this.connectionFactory.getClass()));
         }
      } catch (SQLException ex) {
         throw new RuntimeException(ex);
      }
   }

   @Override
   public void shutdown() {
      try {
         this.connectionFactory.shutdown();
      } catch (SQLException ex) {
         throw new RuntimeException(ex);
      }
   }
}
