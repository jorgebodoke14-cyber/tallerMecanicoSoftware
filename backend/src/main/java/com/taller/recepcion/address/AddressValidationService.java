package com.taller.recepcion.address;

import com.taller.recepcion.inegi.InegiCatalogFacade;
import com.taller.recepcion.inegi.InegiStreet;
import com.taller.recepcion.postal.PostalCatalogFacade;
import com.taller.recepcion.postal.PostalDtos.Address;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;

/** Single source of truth for catalog-backed postal and INEGI address rules. */
@Service
public class AddressValidationService {
  private static final Pattern POSTAL_CODE = Pattern.compile("^\\d{5}$");
  private final PostalCatalogFacade postalCatalog;
  private final InegiCatalogFacade inegiCatalog;

  public AddressValidationService(PostalCatalogFacade postalCatalog, InegiCatalogFacade inegiCatalog) {
    this.postalCatalog = postalCatalog;
    this.inegiCatalog = inegiCatalog;
  }

  public ValidatedAddress validate(StructuredAddress input) {
    required(input.street(), "Calle", 2, 150);
    required(input.exteriorNumber(), "Numero exterior", 1, 30);
    if (input.interiorNumber() != null && input.interiorNumber().trim().length() > 30) {
      throw new IllegalArgumentException("Numero interior demasiado largo");
    }
    if (input.postalCode() == null || !POSTAL_CODE.matcher(input.postalCode()).matches()) {
      throw new IllegalArgumentException("El codigo postal debe tener 5 digitos");
    }
    required(input.stateCode(), "Clave de estado", 2, 2);
    required(input.municipalityCode(), "Clave de municipio", 1, 3);
    required(input.settlementId(), "Asentamiento", 3, 140);

    Address postal = postalCatalog.requireAddress(input.stateCode(), input.municipalityCode(), input.settlementId(), input.postalCode());
    String source = input.streetSource() == null ? "" : input.streetSource().trim().toUpperCase(Locale.ROOT);
    InegiStreet street = null;
    if (!"MANUAL".equals(source)) {
      if (!"INEGI".equals(source) || input.streetCode() == null || input.streetCode().isBlank()) {
        throw new IllegalArgumentException("Selecciona una vialidad INEGI o captura la calle manualmente");
      }
      street = inegiCatalog.requireStreet(input.streetCode(), input.stateCode(), input.municipalityCode());
    }
    return new ValidatedAddress(postal, street);
  }

  private static void required(String value, String field, int min, int max) {
    if (value == null || value.trim().length() < min || value.trim().length() > max) {
      throw new IllegalArgumentException(field + " debe tener entre " + min + " y " + max + " caracteres");
    }
  }
}
