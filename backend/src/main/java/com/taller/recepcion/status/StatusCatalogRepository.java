package com.taller.recepcion.status;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StatusCatalogRepository extends JpaRepository<StatusCatalog, Long> {
  Optional<StatusCatalog> findByValueIgnoreCase(String value);
  boolean existsByValueIgnoreCase(String value);
  List<StatusCatalog> findAllByOrderByValueAsc();
}
