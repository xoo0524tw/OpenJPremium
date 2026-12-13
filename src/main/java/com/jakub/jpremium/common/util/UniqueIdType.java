package com.jakub.jpremium.common.util;

public enum UniqueIdType {
   FIXED,
   REAL,
   OFFLINE;

   public boolean supportsPremiumSwitch() {
      return this == FIXED || this == REAL;
   }

   public boolean usesRealUniqueId() {
      return this == FIXED || this == OFFLINE;
   }
}
