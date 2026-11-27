package com.taller.recepcion.branches;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "branches")
public class Branch {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;
  @Column(nullable = false, unique = true, updatable = false)
  private String code;
  @Column(nullable = false)
  private String name;
  private String fullAddress;
  private String state;
  private String municipality;
  private String neighborhood;
  private String postalCode;
  private String stateCode;
  private String municipalityCode;
  private String settlementId;
  private String street;
  private String streetType;
  private String streetCode;
  private String streetSource;
  private String exteriorNumber;
  private String interiorNumber;
  private String legalName;
  private String phone;
  @Column(unique = true)
  private String rfc;
  private String email;
  private String photoKey;
  private String photoMimeType;
  public Long getId() { return id; }
  public String getCode() { return code; }
  public void setCode(String code) { this.code = code; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getFullAddress() { return fullAddress; }
  public void setFullAddress(String fullAddress) { this.fullAddress = fullAddress; }
  public String getState() { return state; }
  public void setState(String state) { this.state = state; }
  public String getMunicipality() { return municipality; }
  public void setMunicipality(String municipality) { this.municipality = municipality; }
  public String getNeighborhood() { return neighborhood; }
  public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }
  public String getPostalCode() { return postalCode; }
  public void setPostalCode(String postalCode) { this.postalCode = postalCode; }
  public String getStateCode() { return stateCode; }
  public void setStateCode(String stateCode) { this.stateCode = stateCode; }
  public String getMunicipalityCode() { return municipalityCode; }
  public void setMunicipalityCode(String municipalityCode) { this.municipalityCode = municipalityCode; }
  public String getSettlementId() { return settlementId; }
  public void setSettlementId(String settlementId) { this.settlementId = settlementId; }
  public String getStreet() { return street; }
  public void setStreet(String street) { this.street = street; }
  public String getStreetType() { return streetType; }
  public void setStreetType(String streetType) { this.streetType = streetType; }
  public String getStreetCode() { return streetCode; }
  public void setStreetCode(String streetCode) { this.streetCode = streetCode; }
  public String getStreetSource() { return streetSource; }
  public void setStreetSource(String streetSource) { this.streetSource = streetSource; }
  public String getExteriorNumber() { return exteriorNumber; }
  public void setExteriorNumber(String exteriorNumber) { this.exteriorNumber = exteriorNumber; }
  public String getInteriorNumber() { return interiorNumber; }
  public void setInteriorNumber(String interiorNumber) { this.interiorNumber = interiorNumber; }
  public String getLegalName() { return legalName; }
  public void setLegalName(String legalName) { this.legalName = legalName; }
  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }
  public String getRfc() { return rfc; }
  public void setRfc(String rfc) { this.rfc = rfc; }
  public String getEmail() { return email; }
  public void setEmail(String email) { this.email = email; }
  public String getPhotoKey() { return photoKey; }
  public void setPhotoKey(String photoKey) { this.photoKey = photoKey; }
  public String getPhotoMimeType() { return photoMimeType; }
  public void setPhotoMimeType(String photoMimeType) { this.photoMimeType = photoMimeType; }
}
