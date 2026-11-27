package com.taller.recepcion.inegi;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InegiStreetRepository extends JpaRepository<InegiStreet, String> {
  List<InegiStreet> findTop20ByStateCodeAndMunicipalityCodeAndNormalizedNameContainingOrderByNormalizedNameAsc(String stateCode, String municipalityCode, String query);
}
