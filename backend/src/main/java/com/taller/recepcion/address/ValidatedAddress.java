package com.taller.recepcion.address;

import com.taller.recepcion.inegi.InegiStreet;
import com.taller.recepcion.postal.PostalDtos.Address;

/** Catalog-verified address names plus the optional selected INEGI street. */
public record ValidatedAddress(Address postal, InegiStreet street) { }
