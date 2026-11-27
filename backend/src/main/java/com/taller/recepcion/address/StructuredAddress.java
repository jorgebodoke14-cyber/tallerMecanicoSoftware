package com.taller.recepcion.address;

/** Transport object shared by every form that persists a catalog-backed address. */
public record StructuredAddress(String street, String streetType, String streetCode, String streetSource,
    String exteriorNumber, String interiorNumber, String postalCode, String stateCode,
    String municipalityCode, String settlementId) { }
