package com.taller.recepcion.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;

class BootstrapAdminConfigTest {
  @Test void createsNormalizedAdministratorWithoutBranchAndHashesPassword() throws Exception {
    UserAccountRepository users = mock(UserAccountRepository.class); PasswordEncoder encoder = mock(PasswordEncoder.class);
    when(users.existsByEmailIgnoreCase("admin@test.local")).thenReturn(false); when(encoder.encode("test-password")).thenReturn("bcrypt-hash");
    CommandLineRunner runner = new BootstrapAdminConfig().bootstrapAdministrator(users, encoder, true, " Admin ", " ADMIN@Test.Local ", "test-password", false); runner.run();
    ArgumentCaptor<UserAccount> saved = ArgumentCaptor.forClass(UserAccount.class); verify(users).save(saved.capture());
    assertEquals("admin@test.local", saved.getValue().getEmail()); assertEquals(Role.ADMINISTRATOR, saved.getValue().getRole()); assertNull(saved.getValue().getBranch()); assertEquals("bcrypt-hash", saved.getValue().getPasswordHash()); verify(encoder).encode("test-password");
  }
  @Test void isIdempotentWhenAdministratorAlreadyExists() throws Exception {
    UserAccountRepository users = mock(UserAccountRepository.class); when(users.existsByEmailIgnoreCase("admin@test.local")).thenReturn(true);
    new BootstrapAdminConfig().bootstrapAdministrator(users, mock(PasswordEncoder.class), true, "Admin", "admin@test.local", "test-password", false).run(); verify(users, never()).save(any());
  }
}
