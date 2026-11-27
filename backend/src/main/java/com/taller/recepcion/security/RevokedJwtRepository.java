package com.taller.recepcion.security;

import java.time.Instant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RevokedJwtRepository extends JpaRepository<RevokedJwt, String> {
  @Modifying
  @Query("delete from RevokedJwt r where r.expiresAt < :now")
  int deleteExpired(@Param("now") Instant now);
}
