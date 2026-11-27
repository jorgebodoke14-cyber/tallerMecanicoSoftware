package com.taller.recepcion.inegi;

import com.taller.recepcion.postal.importer.SepomexCatalogParser;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InegiCatalogFacade {
  private final InegiStreetRepository streets;
  public InegiCatalogFacade(InegiStreetRepository streets) { this.streets = streets; }
  @Transactional(readOnly = true)
  public List<InegiStreetResponse> search(String stateCode, String municipalityCode, String query) {
    if (!stateCode.matches("\\d{2}") || !municipalityCode.matches("\\d{3}")) throw new IllegalArgumentException("El contexto territorial no es valido");
    String normalized = SepomexCatalogParser.normalize(query);
    if (normalized.length() < 2) return List.of();
    return streets.findTop20ByStateCodeAndMunicipalityCodeAndNormalizedNameContainingOrderByNormalizedNameAsc(stateCode, municipalityCode, normalized)
        .stream().map(InegiStreetResponse::from).toList();
  }
  @Transactional(readOnly = true)
  public InegiStreet requireStreet(String id, String stateCode, String municipalityCode) {
    InegiStreet street = streets.findById(id).orElseThrow(() -> new IllegalArgumentException("La vialidad seleccionada no existe en el catalogo INEGI"));
    if (!street.getStateCode().equals(stateCode) || !street.getMunicipalityCode().equals(municipalityCode)) throw new IllegalArgumentException("La vialidad no corresponde al municipio seleccionado");
    return street;
  }
}
