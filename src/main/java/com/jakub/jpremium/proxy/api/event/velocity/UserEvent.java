package com.jakub.jpremium.proxy.api.event.velocity;

import com.jakub.jpremium.proxy.api.user.User;
import com.velocitypowered.api.command.CommandSource;
import java.util.Objects;
import java.util.Optional;

public class UserEvent {
   private final User userProfile;
   private final CommandSource commandSource;

   public User getUserProfile() {
      return this.userProfile;
   }

   public Optional<CommandSource> getCommandSource() {
      return Optional.ofNullable(this.commandSource);
   }

   public UserEvent(User user2, CommandSource sender) {
      Objects.requireNonNull(user2, "userProfile");
      this.userProfile = user2;
      this.commandSource = sender;
   }

   public static class ActivateSecondFactor extends UserEvent {
      public ActivateSecondFactor(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class ChangeEmailAddress extends UserEvent {
      public ChangeEmailAddress(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class ChangePassword extends UserEvent {
      public ChangePassword(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class Cracked extends UserEvent {
      public Cracked(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class CreatePassword extends UserEvent {
      public CreatePassword(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class DeactivateSecondFactor extends UserEvent {
      public DeactivateSecondFactor(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class DestroySession extends UserEvent {
      public DestroySession(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class FailedLogin extends UserEvent {
      private final UserEvent.FailedLogin.Reason reason;

      public UserEvent.FailedLogin.Reason getReason() {
         return this.reason;
      }

      public FailedLogin(User user2, CommandSource sender, UserEvent.FailedLogin.Reason reason2) {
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
      public Login(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class Premium extends UserEvent {
      public Premium(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class RecoveryPassword extends UserEvent {
      public RecoveryPassword(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class Register extends UserEvent {
      public Register(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class RequestSecondFactor extends UserEvent {
      public RequestSecondFactor(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class StartSession extends UserEvent {
      public StartSession(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }

   public static class Unregister extends UserEvent {
      public Unregister(User user2, CommandSource sender) {
         super(user2, sender);
      }
   }
}
