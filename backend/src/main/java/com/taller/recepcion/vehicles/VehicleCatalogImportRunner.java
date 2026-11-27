package com.taller.recepcion.vehicles;

import java.nio.file.Path;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

/** Runs only when explicitly invoked by the local catalog import script. */
@Component
public class VehicleCatalogImportRunner implements CommandLineRunner {
  private final ApplicationArguments args;
  private final VehicleCatalogImportService importer;
  private final ConfigurableApplicationContext context;

  public VehicleCatalogImportRunner(ApplicationArguments args, VehicleCatalogImportService importer,
      ConfigurableApplicationContext context) {
    this.args = args;
    this.importer = importer;
    this.context = context;
  }

  @Override
  public void run(String... ignored) throws Exception {
    if (!args.containsOption("import-sat-text")) return;
    String input = args.getOptionValues("import-sat-text").getFirst();
    String version = args.containsOption("vehicle-catalog-version")
        ? args.getOptionValues("vehicle-catalog-version").getFirst() : "RMF-2026-12a";
    int imported = importer.importSatText(Path.of(input), version);
    System.out.println("Catálogo vehicular SAT importado/actualizado: " + imported + " claves procesadas");
    context.close();
  }
}
