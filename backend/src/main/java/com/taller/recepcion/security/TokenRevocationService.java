package com.taller.recepcion.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TokenRevocationService {
  private final RevokedJwtRepository revoked;
  private final JwtService jwt;

  public TokenRevocationService(RevokedJwtRepository revoked, JwtService jwt) {
    this.revoked = revoked;
    this.jwt = jwt;
  }

  @Transactional(readOnly = true)
  public boolean isRevoked(String token) { return revoked.existsById(hash(token)); }

  @Transactional
  public void revoke(String token) {
    Instant expiration = jwt.expiration(token);
    revoked.deleteExpired(Instant.now());
    revoked.save(new RevokedJwt(hash(token), expiration));
  }

  static String hash(String token) {
    try {
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException exception) {
      throw new IllegalStateException("SHA-256 no disponible", exception);
    }
  }
}
