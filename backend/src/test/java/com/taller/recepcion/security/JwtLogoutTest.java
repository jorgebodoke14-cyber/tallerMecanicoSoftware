package com.taller.recepcion.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.taller.recepcion.auth.AuthController;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;

class JwtLogoutTest {
  @AfterEach void clearSecurity() { SecurityContextHolder.clearContext(); }

  @Test void logoutRejectsOldTokenAndDoesNotRevokeAnotherSession() throws Exception {
    JwtService jwt = new JwtService("test-only-secret-0123456789-0123456789-0123456789-0123456789-0123456789", 10);
    UserAccount user = new UserAccount();
    user.setEmail("test@example.invalid");
    user.setRole(Role.ADMINISTRATOR);
    String first = jwt.createToken(user), second = jwt.createToken(user);
    assertNotEquals(first, second);

    RevokedJwtRepository repository = mock(RevokedJwtRepository.class);
    Set<String> hashes = new HashSet<>();
    when(repository.existsById(any())).thenAnswer(invocation -> hashes.contains(invocation.getArgument(0)));
    when(repository.save(any())).thenAnswer(invocation -> {
      hashes.add(TokenRevocationService.hash(first));
      return invocation.getArgument(0);
    });
    TokenRevocationService revocation = new TokenRevocationService(repository, jwt);
    CustomUserDetailsService users = mock(CustomUserDetailsService.class);
    when(users.loadUserByUsername(user.getEmail())).thenReturn(User.withUsername(user.getEmail()).password("unused").roles("ADMINISTRATOR").build());
    JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwt, users, revocation);

    assertTrue(authenticated(filter, first));
    assertEquals(204, new AuthController(null, null, revocation).logout("Bearer " + first).getStatusCode().value());
    assertFalse(authenticated(filter, first));
    assertTrue(authenticated(filter, second));
    verify(repository).save(any());
  }

  private boolean authenticated(JwtAuthenticationFilter filter, String token) throws Exception {
    SecurityContextHolder.clearContext();
    var request = new MockHttpServletRequest();
    request.addHeader("Authorization", "Bearer " + token);
    filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());
    return SecurityContextHolder.getContext().getAuthentication() != null;
  }
}
