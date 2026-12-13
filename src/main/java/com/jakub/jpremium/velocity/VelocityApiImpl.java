package com.jakub.jpremium.velocity;

import com.jakub.jpremium.common.crypto.PasswordHasher;
import com.jakub.jpremium.common.user.UserProfile;
import com.jakub.jpremium.proxy.api.App;
import com.jakub.jpremium.proxy.api.user.User;
import com.jakub.jpremium.velocity.command.admin.ForceChangeEmailAddressCommand;
import com.jakub.jpremium.velocity.command.admin.ForceChangePasswordCommand;
import com.jakub.jpremium.velocity.command.admin.ForceCrackedCommand;
import com.jakub.jpremium.velocity.command.admin.ForceCreatePasswordCommand;
import com.jakub.jpremium.velocity.command.admin.ForceDestroySessionCommand;
import com.jakub.jpremium.velocity.command.admin.ForceLoginCommand;
import com.jakub.jpremium.velocity.command.admin.ForcePremiumCommand;
import com.jakub.jpremium.velocity.command.admin.ForcePurgeUserProfileCommand;
import com.jakub.jpremium.velocity.command.admin.ForceRegisterCommand;
import com.jakub.jpremium.velocity.command.admin.ForceStartSessionCommand;
import com.jakub.jpremium.velocity.command.admin.ForceUnregisterCommand;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public class VelocityApiImpl implements App {
   private final JPremiumVelocity a;
   private final ForceLoginCommand b;
   private final ForceRegisterCommand c;
   private final ForceUnregisterCommand d;
   private final ForceChangePasswordCommand e;
   private final ForceCreatePasswordCommand f;
   private final ForcePremiumCommand g;
   private final ForceCrackedCommand h;
   private final ForceStartSessionCommand i;
   private final ForceDestroySessionCommand j;
   private final ForceChangeEmailAddressCommand k;
   private final ForcePurgeUserProfileCommand l;

   public VelocityApiImpl(JPremiumVelocity plugin) {
      this.a = plugin;
      this.b = new ForceLoginCommand(plugin);
      this.c = new ForceRegisterCommand(plugin);
      this.d = new ForceUnregisterCommand(plugin);
      this.e = new ForceChangePasswordCommand(plugin);
      this.f = new ForceCreatePasswordCommand(plugin);
      this.g = new ForcePremiumCommand(plugin);
      this.h = new ForceCrackedCommand(plugin);
      this.i = new ForceStartSessionCommand(plugin);
      this.j = new ForceDestroySessionCommand(plugin);
      this.k = new ForceChangeEmailAddressCommand(plugin);
      this.l = new ForcePurgeUserProfileCommand(plugin);
   }

   @Override
   public Set<? extends User> getUserProfiles() {
      return this.a.getUserManager().getAllUsers();
   }

   @Override
   public Optional<? extends User> getUserProfileByUniqueId(UUID uniqueId) {
      return this.a.getUserManager().getByUniqueId(Objects.requireNonNull(uniqueId, "uniqueId"));
   }

   @Override
   public Optional<? extends User> getUserProfileByPremiumId(UUID uniqueId) {
      return this.a.getUserManager().getByPremiumId(Objects.requireNonNull(uniqueId, "premiumId"));
   }

   @Override
   public Optional<? extends User> getUserProfileByNickname(String str) {
      return this.a.getUserManager().getByNickname(Objects.requireNonNull(str, "nickname"));
   }

   @Override
   public Optional<? extends User> fetchUserProfileByUniqueId(UUID uniqueId) {
      return this.a.getUserRepository().findByUniqueId(Objects.requireNonNull(uniqueId, "uniqueId"));
   }

   @Override
   public Optional<? extends User> fetchUserProfileByPremiumId(UUID uniqueId) {
      return this.a.getUserRepository().findByPremiumId(Objects.requireNonNull(uniqueId, "premiumId"));
   }

   @Override
   public Optional<? extends User> fetchUserProfileByNickname(String str) {
      return this.a.getUserRepository().findByNickname(Objects.requireNonNull(str, "nickname"));
   }

   @Override
   public void forceLogin(User user2) {
      this.b.executeProgrammatically((UserProfile)user2);
   }

   @Override
   public void forceRegister(User user2, String str) {
      this.c.executeProgrammatically((UserProfile)user2, str);
   }

   @Override
   public void forceUnregister(User user2) {
      this.d.executeProgrammatically((UserProfile)user2);
   }

   @Override
   public void forceChangePassword(User user2, String str) {
      this.e.executeProgrammatically((UserProfile)user2, str);
   }

   @Override
   public void forceCreatePassword(User user2, String str) {
      this.f.executeProgrammatically((UserProfile)user2, str);
   }

   @Override
   public void forcePremium(User user2) {
      this.g.executeProgrammatically((UserProfile)user2);
   }

   @Override
   public void forceCracked(User user2) {
      this.h.executeProgrammatically((UserProfile)user2);
   }

   @Override
   public void forceStartSession(User user2) {
      this.i.executeProgrammatically((UserProfile)user2);
   }

   @Override
   public void forceDestroySession(User user2) {
      this.j.executeProgrammatically((UserProfile)user2);
   }

   @Override
   public void forceChangeEmailAddress(User user2, String str) {
      this.k.executeProgrammatically((UserProfile)user2, str);
   }

   @Override
   public void forcePurgeUserProfile(User user2) {
      this.l.executeProgrammatically((UserProfile)user2);
   }

   @Override
   public void forceRecoveryPassword(User user2) {
      throw new UnsupportedOperationException();
   }

   @Override
   public boolean validatePassword(User user2, String str) {
      Objects.requireNonNull(user2, "user");
      Objects.requireNonNull(str, "password");
      if (user2.hasHashedPassword()) {
         return PasswordHasher.verify(str, user2.getHashedPassword());
      } else {
         throw new IllegalStateException("This user does not have a password!");
      }
   }

   @Override
   public boolean validateSecondFactorCode(User user2, int num) {
      Objects.requireNonNull(user2, "user");
      if (user2.hasVerificationToken()) {
         return this.a.getGoogleAuthenticator().authorize(user2.getVerificationToken(), num);
      } else {
         throw new IllegalStateException("This user does not have a second factor secret!");
      }
   }
}
