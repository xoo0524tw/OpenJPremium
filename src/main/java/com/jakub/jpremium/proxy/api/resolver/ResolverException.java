package com.jakub.jpremium.proxy.api.resolver;

public class ResolverException extends RuntimeException {
   public ResolverException(String str) {
      super(str);
   }

   public ResolverException(Throwable ex) {
      super(ex);
   }
}
