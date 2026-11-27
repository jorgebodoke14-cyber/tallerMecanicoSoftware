package com.taller.recepcion.inegi;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class InegiLocalityId implements Serializable {
  @Column(name = "state_code", length = 2) private String stateCode;
  @Column(name = "municipality_code", length = 3) private String municipalityCode;
  @Column(name = "locality_code", length = 4) private String localityCode;
  public InegiLocalityId() {}
  public InegiLocalityId(String stateCode, String municipalityCode, String localityCode) { this.stateCode = stateCode; this.municipalityCode = municipalityCode; this.localityCode = localityCode; }
  public String getStateCode() { return stateCode; } public String getMunicipalityCode() { return municipalityCode; } public String getLocalityCode() { return localityCode; }
  @Override public boolean equals(Object other) { if (this == other) return true; if (!(other instanceof InegiLocalityId id)) return false; return Objects.equals(stateCode, id.stateCode) && Objects.equals(municipalityCode, id.municipalityCode) && Objects.equals(localityCode, id.localityCode); }
  @Override public int hashCode() { return Objects.hash(stateCode, municipalityCode, localityCode); }
}
