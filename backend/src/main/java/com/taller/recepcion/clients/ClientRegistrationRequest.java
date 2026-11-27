package com.taller.recepcion.clients;

import java.time.LocalDate;
import org.springframework.web.multipart.MultipartFile;

/** Transport object intentionally keeps the former constructor for historical Phase 03 tests. */
public class ClientRegistrationRequest {
  private String fullName, firstName, paternalSurname, maternalSurname, curp, rfc, alternateContactName;
  private Integer age; private LocalDate birthDate; private String personalPhone, workPhone, email, workEmail;
  private String street, streetType, streetCode, streetSource, exteriorNumber, interiorNumber, neighborhood, municipality, state, postalCode, stateCode, municipalityCode, settlementId;
  private Long branchId; private MultipartFile photo;
  public ClientRegistrationRequest(String fullName, String alternateContactName, Integer age, LocalDate birthDate, String personalPhone, String workPhone,
      String email, String workEmail, String street, String streetType, String streetCode, String streetSource, String exteriorNumber, String interiorNumber,
      String neighborhood, String municipality, String state, String postalCode, String stateCode, String municipalityCode, String settlementId, MultipartFile photo) {
    this.fullName=fullName; this.alternateContactName=alternateContactName; this.age=age; this.birthDate=birthDate; this.personalPhone=personalPhone; this.workPhone=workPhone; this.email=email; this.workEmail=workEmail; this.street=street; this.streetType=streetType; this.streetCode=streetCode; this.streetSource=streetSource; this.exteriorNumber=exteriorNumber; this.interiorNumber=interiorNumber; this.neighborhood=neighborhood; this.municipality=municipality; this.state=state; this.postalCode=postalCode; this.stateCode=stateCode; this.municipalityCode=municipalityCode; this.settlementId=settlementId; this.photo=photo;
  }
  public String fullName(){return fullName;} public String firstName(){return firstName;} public String paternalSurname(){return paternalSurname;} public String maternalSurname(){return maternalSurname;} public String curp(){return curp;} public String rfc(){return rfc;} public String alternateContactName(){return alternateContactName;} public Integer age(){return age;} public LocalDate birthDate(){return birthDate;} public String personalPhone(){return personalPhone;} public String workPhone(){return workPhone;} public String email(){return email;} public String workEmail(){return workEmail;} public String street(){return street;} public String streetType(){return streetType;} public String streetCode(){return streetCode;} public String streetSource(){return streetSource;} public String exteriorNumber(){return exteriorNumber;} public String interiorNumber(){return interiorNumber;} public String neighborhood(){return neighborhood;} public String municipality(){return municipality;} public String state(){return state;} public String postalCode(){return postalCode;} public String stateCode(){return stateCode;} public String municipalityCode(){return municipalityCode;} public String settlementId(){return settlementId;} public Long branchId(){return branchId;} public MultipartFile photo(){return photo;}
  public ClientRegistrationRequest setIdentity(String firstName, String paternalSurname, String maternalSurname, String curp, String rfc) { this.firstName=firstName; this.paternalSurname=paternalSurname; this.maternalSurname=maternalSurname; this.curp=curp; this.rfc=rfc; return this; }
  public ClientRegistrationRequest setBranchId(Long branchId) { this.branchId=branchId; return this; }
}
