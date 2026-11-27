package com.taller.recepcion.branches;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BranchRepository extends JpaRepository<Branch, Long> {
  Optional<Branch> findByCode(String code);
  Optional<Branch> findByRfc(String rfc);
  boolean existsByRfc(String rfc);
}
