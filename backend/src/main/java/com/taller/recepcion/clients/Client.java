package com.taller.recepcion.clients;

import com.taller.recepcion.branches.Branch;
import com.taller.recepcion.status.StatusCatalog;
import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "clients", uniqueConstraints = {
    @UniqueConstraint(name = "uk_client_branch_email", columnNames = {"branch_id", "email"}),
    @UniqueConstraint(name = "uk_client_branch_phone", columnNames = {"branch_id", "personal_phone"})
})
public class Client {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @ManyToOne(optional = false) @JoinColumn(name = "branch_id", nullable = false) private Branch branch;
  @Column(nullable = false) private String fullName;
  private String firstName;
  private String paternalSurname;
  private String maternalSurname;
  @Column(unique = true) private String curp;
  @Column(unique = true) private String rfc;
  @Column(nullable = false) private String alternateContactName;
  @Column(nullable = false) private Integer age;
  @Column(nullable = false) private LocalDate birthDate;
  @Column(name = "personal_phone", nullable = false) private String personalPhone;
  private String workPhone;
  @Column(nullable = false) private String email;
  private String workEmail;
  @Column(nullable = false) private String photoKey;
  @Column(nullable = false) private String photoMimeType;
  @Column(nullable = false) private String street;
  private String streetType;
  private String streetCode;
  @Column(nullable = false) private String streetSource;
  @Column(nullable = false) private String exteriorNumber;
  private String interiorNumber;
  @Column(nullable = false) private String neighborhood;
  @Column(nullable = false) private String municipality;
  @Column(nullable = false) private String state;
  @Column(nullable = false) private String postalCode;
  private String stateCode;
  private String municipalityCode;
  private String settlementId;
  @Column(nullable = false) private Instant createdAt;
  // Nullable during schema upgrade only; the migration runner fills every historical row before the app serves requests.
  @ManyToOne @JoinColumn(name = "status_id") private StatusCatalog status;
  @PrePersist void onCreate() { createdAt = Instant.now(); }
  public Long getId() { return id; } public Branch getBranch() { return branch; } public void setBranch(Branch v) { branch=v; }
  public String getFullName() { return fullName; } public void setFullName(String v) { fullName=v; }
  public String getFirstName() { return firstName; } public void setFirstName(String v) { firstName=v; }
  public String getPaternalSurname() { return paternalSurname; } public void setPaternalSurname(String v) { paternalSurname=v; }
  public String getMaternalSurname() { return maternalSurname; } public void setMaternalSurname(String v) { maternalSurname=v; }
  public String getCurp() { return curp; } public void setCurp(String v) { curp=v; }
  public String getRfc() { return rfc; } public void setRfc(String v) { rfc=v; }
  public String getAlternateContactName() { return alternateContactName; } public void setAlternateContactName(String v) { alternateContactName=v; }
  public Integer getAge() { return age; } public void setAge(Integer v) { age=v; }
  public LocalDate getBirthDate() { return birthDate; } public void setBirthDate(LocalDate v) { birthDate=v; }
  public String getPersonalPhone() { return personalPhone; } public void setPersonalPhone(String v) { personalPhone=v; }
  public String getWorkPhone() { return workPhone; } public void setWorkPhone(String v) { workPhone=v; } public String getEmail() { return email; } public void setEmail(String v) { email=v; } public String getWorkEmail() { return workEmail; } public void setWorkEmail(String v) { workEmail=v; }
  public void setPhotoKey(String v) { photoKey=v; } public String getPhotoKey() { return photoKey; } public void setPhotoMimeType(String v) { photoMimeType=v; } public String getPhotoMimeType() { return photoMimeType; }
  public void setStreet(String v) { street=v; } public void setNeighborhood(String v) { neighborhood=v; } public void setMunicipality(String v) { municipality=v; } public void setState(String v) { state=v; } public void setPostalCode(String v) { postalCode=v; }
  public String getStreet() { return street; } public String getStreetType() { return streetType; } public void setStreetType(String v) { streetType=v; } public String getStreetCode() { return streetCode; } public void setStreetCode(String v) { streetCode=v; } public String getStreetSource() { return streetSource; } public void setStreetSource(String v) { streetSource=v; } public String getExteriorNumber() { return exteriorNumber; } public void setExteriorNumber(String v) { exteriorNumber=v; } public String getInteriorNumber() { return interiorNumber; } public void setInteriorNumber(String v) { interiorNumber=v; }
  public String getNeighborhood() { return neighborhood; } public String getMunicipality() { return municipality; }
  public String getState() { return state; } public String getPostalCode() { return postalCode; }
  public Instant getCreatedAt() { return createdAt; }
  public String getStateCode() { return stateCode; } public void setStateCode(String value) { stateCode = value; }
  public String getMunicipalityCode() { return municipalityCode; } public void setMunicipalityCode(String value) { municipalityCode = value; }
  public String getSettlementId() { return settlementId; } public void setSettlementId(String value) { settlementId = value; }
  public StatusCatalog getStatus() { return status; }
  public void setStatus(StatusCatalog status) { this.status = status; }
}
