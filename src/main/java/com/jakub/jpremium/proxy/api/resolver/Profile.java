package com.jakub.jpremium.proxy.api.resolver;

import com.jakub.jpremium.common.util.CommonUtil;
import java.util.Objects;
import java.util.UUID;

public record Profile(UUID id, String name) {
   public Profile(UUID id, String name) {
      Objects.requireNonNull(id);
      Objects.requireNonNull(name);
      this.id = id;
      this.name = name;
   }

   public static Profile of(String str, String str2) {
      return new Profile(CommonUtil.uuidFromString(str), str2);
   }
}
