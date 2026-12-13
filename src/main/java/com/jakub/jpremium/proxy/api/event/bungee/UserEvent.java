package com.jakub.jpremium.proxy.api.event.bungee;

import com.jakub.jpremium.proxy.api.user.User;
import java.util.Objects;
import java.util.Optional;
import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.plugin.Event;

public class UserEvent extends Event {
   private final User userProfile;
   private final CommandSender commandSender;

   public User getUserProfile() {
      return this.userProfile;
   }

   public Optional<CommandSender> getCommandSender() {
      return Optional.ofNullable(this.commandSender);
   }

   public UserEvent(User user2, CommandSender sender) {
      Objects.requireNonNull(user2, "userProfile");
      this.userProfile = user2;
      this.commandSender = sender;
   }

   public static class ActivateSecondFactor extends UserEvent {
      public ActivateSecondFactor(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class ChangeEmailAddress extends UserEvent {
      public ChangeEmailAddress(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class ChangePassword extends UserEvent {
      public ChangePassword(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class Cracked extends UserEvent {
      public Cracked(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class CreatePassword extends UserEvent {
      public CreatePassword(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class DeactivateSecondFactor extends UserEvent {
      public DeactivateSecondFactor(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class DestroySession extends UserEvent {
      public DestroySession(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class FailedLogin extends UserEvent {
      private final UserEvent.FailedLogin.Reason reason;

      public UserEvent.FailedLogin.Reason getReason() {
         return this.reason;
      }

      public FailedLogin(User user2, CommandSender sender, UserEvent.FailedLogin.Reason reason2) {
         super(user2, sender);
         this.reason = reason2;
      }

      public enum Reason {
         WRONG_PASSWORD,
         WRONG_TOTP,
         TIMEOUT;
      }
   }

   public static class Login extends UserEvent {
      public Login(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class Premium extends UserEvent {
      public Premium(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class RecoveryPassword extends UserEvent {
      public RecoveryPassword(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class Register extends UserEvent {
      public Register(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class RequestSecondFactor extends UserEvent {
      public RequestSecondFactor(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class StartSession extends UserEvent {
      public StartSession(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }

   public static class Unregister extends UserEvent {
      public Unregister(User user2, CommandSender sender) {
         super(user2, sender);
      }
   }
}
