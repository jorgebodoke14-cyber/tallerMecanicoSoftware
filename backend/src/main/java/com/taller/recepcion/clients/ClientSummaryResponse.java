package com.taller.recepcion.clients;

import java.time.Instant;

public record ClientSummaryResponse(
    Long id, String fullName, String curp, String rfc, String email, String personalPhone, String workPhone,
    String firstName, String paternalSurname, String maternalSurname, String alternateContactName, java.time.LocalDate birthDate,
    String workEmail, String street, String streetType, String streetCode, String streetSource, String exteriorNumber,
    String interiorNumber, String neighborhood, String municipality, String state, String postalCode, String stateCode,
    String municipalityCode, String settlementId, Long branchId, String branchName, String status, Instant createdAt) {
  static ClientSummaryResponse from(Client client) {
    return new ClientSummaryResponse(
        client.getId(), client.getFullName(), client.getCurp(), client.getRfc(), client.getEmail(), client.getPersonalPhone(),
        client.getWorkPhone(), client.getFirstName(), client.getPaternalSurname(), client.getMaternalSurname(), client.getAlternateContactName(),
        client.getBirthDate(), client.getWorkEmail(), client.getStreet(), client.getStreetType(), client.getStreetCode(), client.getStreetSource(),
        client.getExteriorNumber(), client.getInteriorNumber(), client.getNeighborhood(), client.getMunicipality(), client.getState(),
        client.getPostalCode(), client.getStateCode(), client.getMunicipalityCode(), client.getSettlementId(), client.getBranch().getId(), client.getBranch().getName(), client.getStatus().getValue(), client.getCreatedAt());
  }
}
