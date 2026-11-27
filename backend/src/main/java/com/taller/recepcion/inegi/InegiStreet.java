package com.taller.recepcion.inegi;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "inegi_streets", indexes = {
    @Index(name = "idx_inegi_street_context", columnList = "state_code,municipality_code,locality_code"),
    @Index(name = "idx_inegi_street_search", columnList = "state_code,municipality_code,normalized_name")
})
public class InegiStreet {
  @Id @Column(length = 64) private String id;
  @Column(name = "state_code", length = 2, nullable = false) private String stateCode;
  @Column(name = "municipality_code", length = 3, nullable = false) private String municipalityCode;
  @Column(name = "locality_code", length = 4, nullable = false) private String localityCode;
  @Column(name = "street_code", length = 5, nullable = false) private String streetCode;
  @Column(nullable = false, length = 110) private String name;
  @Column(name = "normalized_name", nullable = false, length = 120) private String normalizedName;
  @Column(name = "street_type", nullable = false, length = 20) private String streetType;
  @Column(nullable = false, length = 10) private String scope;
  public String getId() { return id; } public void setId(String id) { this.id = id; }
  public String getStateCode() { return stateCode; } public void setStateCode(String value) { stateCode = value; }
  public String getMunicipalityCode() { return municipalityCode; } public void setMunicipalityCode(String value) { municipalityCode = value; }
  public String getLocalityCode() { return localityCode; } public void setLocalityCode(String value) { localityCode = value; }
  public String getStreetCode() { return streetCode; } public void setStreetCode(String value) { streetCode = value; }
  public String getName() { return name; } public void setName(String value) { name = value; }
  public String getNormalizedName() { return normalizedName; } public void setNormalizedName(String value) { normalizedName = value; }
  public String getStreetType() { return streetType; } public void setStreetType(String value) { streetType = value; }
  public String getScope() { return scope; } public void setScope(String value) { scope = value; }
}
