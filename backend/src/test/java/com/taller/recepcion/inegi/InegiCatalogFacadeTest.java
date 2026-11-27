package com.taller.recepcion.inegi;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InegiCatalogFacadeTest {
  @Mock InegiStreetRepository repository;
  @Test void searchesNormalizedAndLimitsViaRepository() { InegiCatalogFacade facade = new InegiCatalogFacade(repository); InegiStreet street = street("1", "Reforma"); when(repository.findTop20ByStateCodeAndMunicipalityCodeAndNormalizedNameContainingOrderByNormalizedNameAsc("13", "070", "reforma")).thenReturn(List.of(street)); assertEquals("Reforma", facade.search("13", "070", "REFÓRMA").getFirst().name()); }
  @Test void requiresAtLeastTwoCharacters() { assertTrue(new InegiCatalogFacade(repository).search("13", "070", "r").isEmpty()); }
  @Test void rejectsIncompatibleStreet() { InegiCatalogFacade facade = new InegiCatalogFacade(repository); when(repository.findById("1")).thenReturn(Optional.of(street("1", "Reforma"))); assertThrows(IllegalArgumentException.class, () -> facade.requireStreet("1", "13", "071")); }
  private static InegiStreet street(String id, String name) { InegiStreet s = new InegiStreet(); s.setId(id); s.setStateCode("13"); s.setMunicipalityCode("070"); s.setLocalityCode("0001"); s.setStreetCode("1"); s.setName(name); s.setNormalizedName("reforma"); s.setStreetType("CALLE"); s.setScope("URBANO"); return s; }
}
