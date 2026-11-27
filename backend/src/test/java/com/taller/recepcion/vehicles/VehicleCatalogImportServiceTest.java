package com.taller.recepcion.vehicles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleCatalogImportServiceTest {
  @Test void parsesHierarchicalSatEntriesAndContinuationLineAsOneEntry() {
    VehicleCatalogImportService service = new VehicleCatalogImportService(null);
    var entries = service.parseSatLines(List.of(
        "Clave Empresa 04 : Nissan Mexicana, S.A. de C.V.",
        "Modelo 47 : Versa",
        "0044730 Versión 30 : Sense Base T/M 1.6 lts.",
        "          con equipamiento oficial"));
    assertEquals(1, entries.size());
    assertEquals("0044730", entries.getFirst().officialKey());
    assertEquals("Nissan Mexicana, S.A. de C.V.", entries.getFirst().manufacturer());
    assertEquals("Versa", entries.getFirst().model());
    assertEquals("Sense Base T/M 1.6 lts. con equipamiento oficial", entries.getFirst().version());
  }
}
