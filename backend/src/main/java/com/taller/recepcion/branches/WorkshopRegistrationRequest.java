package com.taller.recepcion.branches;

import com.taller.recepcion.address.StructuredAddress;

public record WorkshopRegistrationRequest(String name, String legalName, String phone, String rfc,
    String email, StructuredAddress address) { }
