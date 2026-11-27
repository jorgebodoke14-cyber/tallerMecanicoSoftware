package com.taller.recepcion.vehicles;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
public interface VehicleCatalogRepository extends JpaRepository<VehicleCatalog,Long>{
  Optional<VehicleCatalog> findByOfficialKey(String officialKey);
  @Query("select v from VehicleCatalog v where lower(v.normalizedSearchText) like lower(concat('%',:query,'%')) order by case when lower(v.model) like lower(concat('%',:query,'%')) then 0 else 1 end, v.model") List<VehicleCatalog> search(@Param("query") String query, org.springframework.data.domain.Pageable pageable);
}
