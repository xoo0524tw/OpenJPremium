package com.jakub.jpremium.common.storage;

import java.sql.Array;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.NClob;
import java.sql.PreparedStatement;
import java.sql.SQLClientInfoException;
import java.sql.SQLException;
import java.sql.SQLWarning;
import java.sql.SQLXML;
import java.sql.Savepoint;
import java.sql.ShardingKey;
import java.sql.Statement;
import java.sql.Struct;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Executor;

public class NonClosableConnection implements Connection {
   private final Connection delegate;

   public NonClosableConnection(Connection connection) {
      this.delegate = connection;
   }

   @Override
   public Statement createStatement() throws SQLException {
      return this.delegate.createStatement();
   }

   @Override
   public PreparedStatement prepareStatement(String str) throws SQLException {
      return this.delegate.prepareStatement(str);
   }

   @Override
   public CallableStatement prepareCall(String str) throws SQLException {
      return this.delegate.prepareCall(str);
   }

   @Override
   public String nativeSQL(String str) throws SQLException {
      return this.delegate.nativeSQL(str);
   }

   @Override
   public void setAutoCommit(boolean flag) throws SQLException {
      this.delegate.setAutoCommit(flag);
   }

   @Override
   public boolean getAutoCommit() throws SQLException {
      return this.delegate.getAutoCommit();
   }

   @Override
   public void commit() throws SQLException {
      this.delegate.commit();
   }

   @Override
   public void rollback() throws SQLException {
      this.delegate.rollback();
   }

   @Override
   public void close() throws SQLException {
   }

   @Override
   public boolean isClosed() throws SQLException {
      return this.delegate.isClosed();
   }

   @Override
   public DatabaseMetaData getMetaData() throws SQLException {
      return this.delegate.getMetaData();
   }

   @Override
   public void setReadOnly(boolean flag) throws SQLException {
      this.delegate.setReadOnly(flag);
   }

   @Override
   public boolean isReadOnly() throws SQLException {
      return this.delegate.isReadOnly();
   }

   @Override
   public void setCatalog(String str) throws SQLException {
      this.delegate.setCatalog(str);
   }

   @Override
   public String getCatalog() throws SQLException {
      return this.delegate.getCatalog();
   }

   @Override
   public void setTransactionIsolation(int num) throws SQLException {
      this.delegate.setTransactionIsolation(num);
   }

   @Override
   public int getTransactionIsolation() throws SQLException {
      return this.delegate.getTransactionIsolation();
   }

   @Override
   public SQLWarning getWarnings() throws SQLException {
      return this.delegate.getWarnings();
   }

   @Override
   public void clearWarnings() throws SQLException {
      this.delegate.clearWarnings();
   }

   @Override
   public Statement createStatement(int num, int num2) throws SQLException {
      return this.delegate.createStatement(num, num2);
   }

   @Override
   public PreparedStatement prepareStatement(String str, int num, int num2) throws SQLException {
      return this.delegate.prepareStatement(str, num, num2);
   }

   @Override
   public CallableStatement prepareCall(String str, int num, int num2) throws SQLException {
      return this.delegate.prepareCall(str, num, num2);
   }

   @Override
   public Map<String, Class<?>> getTypeMap() throws SQLException {
      return this.delegate.getTypeMap();
   }

   @Override
   public void setTypeMap(Map<String, Class<?>> map) throws SQLException {
      this.delegate.setTypeMap(map);
   }

   @Override
   public void setHoldability(int num) throws SQLException {
      this.delegate.setHoldability(num);
   }

   @Override
   public int getHoldability() throws SQLException {
      return this.delegate.getHoldability();
   }

   @Override
   public Savepoint setSavepoint() throws SQLException {
      return this.delegate.setSavepoint();
   }

   @Override
   public Savepoint setSavepoint(String str) throws SQLException {
      return this.delegate.setSavepoint(str);
   }

   @Override
   public void rollback(Savepoint savepoint) throws SQLException {
      this.delegate.rollback(savepoint);
   }

   @Override
   public void releaseSavepoint(Savepoint savepoint) throws SQLException {
      this.delegate.releaseSavepoint(savepoint);
   }

   @Override
   public Statement createStatement(int num, int num2, int num3) throws SQLException {
      return this.delegate.createStatement(num, num2, num3);
   }

   @Override
   public PreparedStatement prepareStatement(String str, int num, int num2, int num3) throws SQLException {
      return this.delegate.prepareStatement(str, num, num2, num3);
   }

   @Override
   public CallableStatement prepareCall(String str, int num, int num2, int num3) throws SQLException {
      return this.delegate.prepareCall(str, num, num2, num3);
   }

   @Override
   public PreparedStatement prepareStatement(String str, int num) throws SQLException {
      return this.delegate.prepareStatement(str, num);
   }

   @Override
   public PreparedStatement prepareStatement(String str, int[] indices) throws SQLException {
      return this.delegate.prepareStatement(str, indices);
   }

   @Override
   public PreparedStatement prepareStatement(String str, String[] args) throws SQLException {
      return this.delegate.prepareStatement(str, args);
   }

   @Override
   public Clob createClob() throws SQLException {
      return this.delegate.createClob();
   }

   @Override
   public Blob createBlob() throws SQLException {
      return this.delegate.createBlob();
   }

   @Override
   public NClob createNClob() throws SQLException {
      return this.delegate.createNClob();
   }

   @Override
   public SQLXML createSQLXML() throws SQLException {
      return this.delegate.createSQLXML();
   }

   @Override
   public boolean isValid(int num) throws SQLException {
      return this.delegate.isValid(num);
   }

   @Override
   public void setClientInfo(String str, String str2) throws SQLClientInfoException {
      this.delegate.setClientInfo(str, str2);
   }

   @Override
   public void setClientInfo(Properties properties) throws SQLClientInfoException {
      this.delegate.setClientInfo(properties);
   }

   @Override
   public String getClientInfo(String str) throws SQLException {
      return this.delegate.getClientInfo(str);
   }

   @Override
   public Properties getClientInfo() throws SQLException {
      return this.delegate.getClientInfo();
   }

   @Override
   public Array createArrayOf(String str, Object[] values) throws SQLException {
      return this.delegate.createArrayOf(str, values);
   }

   @Override
   public Struct createStruct(String str, Object[] values) throws SQLException {
      return this.delegate.createStruct(str, values);
   }

   @Override
   public void setSchema(String str) throws SQLException {
      this.delegate.setSchema(str);
   }

   @Override
   public String getSchema() throws SQLException {
      return this.delegate.getSchema();
   }

   @Override
   public void abort(Executor executor) throws SQLException {
      this.delegate.abort(executor);
   }

   @Override
   public void setNetworkTimeout(Executor executor, int num) throws SQLException {
      this.delegate.setNetworkTimeout(executor, num);
   }

   @Override
   public int getNetworkTimeout() throws SQLException {
      return this.delegate.getNetworkTimeout();
   }

   @Override
   public void beginRequest() throws SQLException {
      this.delegate.beginRequest();
   }

   @Override
   public void endRequest() throws SQLException {
      this.delegate.endRequest();
   }

   @Override
   public boolean setShardingKeyIfValid(ShardingKey shardingKey, ShardingKey shardingKey2, int num) throws SQLException {
      return this.delegate.setShardingKeyIfValid(shardingKey, shardingKey2, num);
   }

   @Override
   public boolean setShardingKeyIfValid(ShardingKey shardingKey, int num) throws SQLException {
      return this.delegate.setShardingKeyIfValid(shardingKey, num);
   }

   @Override
   public void setShardingKey(ShardingKey shardingKey, ShardingKey shardingKey2) throws SQLException {
      this.delegate.setShardingKey(shardingKey, shardingKey2);
   }

   @Override
   public void setShardingKey(ShardingKey shardingKey) throws SQLException {
      this.delegate.setShardingKey(shardingKey);
   }

   @Override
   public <T> T unwrap(Class<T> clazz) throws SQLException {
      return this.delegate.unwrap(clazz);
   }

   @Override
   public boolean isWrapperFor(Class<?> clazz) throws SQLException {
      return this.delegate.isWrapperFor(clazz);
   }

   public void closeUnderlying() throws SQLException {
      this.delegate.close();
   }
}
