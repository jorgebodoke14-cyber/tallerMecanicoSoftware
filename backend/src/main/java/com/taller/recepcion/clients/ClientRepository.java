package com.taller.recepcion.clients;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
  boolean existsByBranchIdAndEmailIgnoreCase(Long branchId, String email);
  boolean existsByBranchIdAndPersonalPhone(Long branchId, String personalPhone);
  boolean existsByCurp(String curp);
  boolean existsByRfc(String rfc);
  boolean existsByCurpAndIdNot(String curp, Long id);
  boolean existsByRfcAndIdNot(String rfc, Long id);
  Optional<Client> findByIdAndBranchId(Long id, Long branchId);
  Optional<Client> findByPhotoKeyAndBranchId(String photoKey, Long branchId);
  Page<Client> findAllByBranchId(Long branchId, Pageable pageable);
  boolean existsByStatusId(Long statusId);
  long countByStatusValueIgnoreCase(String value);
  long countByBranchIdAndStatusValueIgnoreCase(Long branchId, String value);
  long countByBranchId(Long branchId);
}
