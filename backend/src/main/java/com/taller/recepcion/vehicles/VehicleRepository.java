package com.taller.recepcion.vehicles;
import java.util.List; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param;
public interface VehicleRepository extends JpaRepository<Vehicle,Long>{boolean existsByVin(String vin);boolean existsBySerialNumber(String serialNumber);List<Vehicle> findAllByClientIdOrderByIdDesc(Long clientId);
 @Query("select v from Vehicle v where (:branchId is null or v.client.branch.id = :branchId) and (str(v.id) = :query or replace(replace(upper(v.vin), ' ', ''), '-', '') = :query or replace(replace(upper(v.plate), ' ', ''), '-', '') = :query) order by v.id desc")
 List<Vehicle> searchVisible(@Param("branchId") Long branchId,@Param("query") String query);
}
