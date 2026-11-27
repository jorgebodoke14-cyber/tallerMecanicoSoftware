package com.taller.recepcion.inegi;

public record InegiStreetResponse(String id, String name, String type, String sourceScope) {
  static InegiStreetResponse from(InegiStreet street) { return new InegiStreetResponse(street.getId(), street.getName(), street.getStreetType(), street.getScope()); }
}
