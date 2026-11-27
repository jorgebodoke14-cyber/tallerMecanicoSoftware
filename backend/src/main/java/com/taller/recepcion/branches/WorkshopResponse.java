package com.taller.recepcion.branches;

public record WorkshopResponse(Long id, String code, String name, String fullAddress, String legalName,
    String phone, String rfc, String email, String photoUrl, String state, String municipality,
    String neighborhood, String postalCode, String street, String streetType, String streetCode,
    String streetSource, String exteriorNumber, String interiorNumber) {
  static WorkshopResponse from(Branch branch) {
    String photoUrl = branch.getPhotoKey() == null ? null : "/api/workshops/photos/" + branch.getPhotoKey();
    return new WorkshopResponse(branch.getId(), branch.getCode(), branch.getName(), branch.getFullAddress(),
        branch.getLegalName(), branch.getPhone(), branch.getRfc(), branch.getEmail(), photoUrl,
        branch.getState(), branch.getMunicipality(), branch.getNeighborhood(), branch.getPostalCode(), branch.getStreet(),
        branch.getStreetType(), branch.getStreetCode(), branch.getStreetSource(), branch.getExteriorNumber(), branch.getInteriorNumber());
  }
}
