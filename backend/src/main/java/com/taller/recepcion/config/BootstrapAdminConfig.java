package com.taller.recepcion.config;

import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Creates the first local administrator only when explicitly enabled by environment. */
@Configuration
public class BootstrapAdminConfig {
  @Bean
  CommandLineRunner bootstrapAdministrator(UserAccountRepository users, PasswordEncoder encoder,
      @Value("${app.bootstrap-admin.enabled:false}") boolean enabled,
      @Value("${app.bootstrap-admin.name:}") String name,
      @Value("${app.bootstrap-admin.email:}") String email,
      @Value("${app.bootstrap-admin.password:}") String password,
      @Value("${app.bootstrap-admin.promote-existing:false}") boolean promoteExisting) {
    return args -> {
      if (!enabled) return;
      String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
      if (name == null || name.isBlank() || normalizedEmail.isBlank() || password == null || password.isBlank()) {
        throw new IllegalStateException("Bootstrap de administrador habilitado sin configuracion completa");
      }
      var existing = users.findByEmailIgnoreCase(normalizedEmail);
      if (existing.isPresent()) {
        if (existing.get().getRole() == Role.ADMINISTRATOR || !promoteExisting) return;
        UserAccount user = existing.get(); user.setName(name.trim()); user.setRole(Role.ADMINISTRATOR); user.setPasswordHash(encoder.encode(password)); user.setActive(true); users.save(user); return;
      }
      if (users.existsByEmailIgnoreCase(normalizedEmail)) return;
      UserAccount admin = new UserAccount();
      admin.setName(name.trim()); admin.setEmail(normalizedEmail); admin.setPasswordHash(encoder.encode(password));
      admin.setRole(Role.ADMINISTRATOR); admin.setActive(true);
      users.save(admin);
    };
  }
}
