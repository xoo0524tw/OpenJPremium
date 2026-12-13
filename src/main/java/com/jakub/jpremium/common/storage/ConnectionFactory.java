package com.jakub.jpremium.common.storage;

import java.sql.Connection;
import java.sql.SQLException;

public interface ConnectionFactory {
   void init();

   void shutdown() throws SQLException;

   Connection getConnection() throws SQLException;
}
