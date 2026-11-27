package com.taller.recepcion.security;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "revoked_jwt", indexes = @Index(name = "idx_revoked_jwt_expires", columnList = "expires_at"))
public class RevokedJwt {
  @Id @Column(length = 64, nullable = false) private String tokenHash;
  @Column(name = "expires_at", nullable = false) private Instant expiresAt;

  protected RevokedJwt() {}
  RevokedJwt(String tokenHash, Instant expiresAt) { this.tokenHash = tokenHash; this.expiresAt = expiresAt; }
}
