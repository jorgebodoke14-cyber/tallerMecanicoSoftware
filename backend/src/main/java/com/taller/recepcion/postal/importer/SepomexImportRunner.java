package com.taller.recepcion.postal.importer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class SepomexImportRunner implements ApplicationRunner {
  private final SepomexCatalogImporter importer;
  private final SepomexCatalogSource source;
  private final String importFile;
  private final String sourceUrl;
  private final boolean importEnabled;
  private final ConfigurableApplicationContext context;
  public SepomexImportRunner(SepomexCatalogImporter importer, SepomexCatalogSource source,
      @Value("${app.postal.import-file:}") String importFile,
      @Value("${app.postal.source-url:https://www.correosdemexico.gob.mx/datosabiertos/cp/cpdescarga.txt}") String sourceUrl,
      @Value("${app.postal.import.enabled:false}") boolean importEnabled,
      ConfigurableApplicationContext context) {
    this.importer = importer; this.source = source; this.importFile = importFile; this.sourceUrl = sourceUrl;
    this.importEnabled = importEnabled; this.context = context;
  }
  @Override public void run(ApplicationArguments arguments) {
    boolean requestedFromCommandLine = arguments.containsOption("app.postal.import.enabled")
        && arguments.getOptionValues("app.postal.import.enabled").stream().anyMatch("true"::equalsIgnoreCase);
    if (!importEnabled && !requestedFromCommandLine) return;
    SepomexCatalogSource.Source catalog = null;
    try {
      catalog = source.resolve(importFile, sourceUrl);
      SepomexCatalogParser.Summary summary = importer.importFile(catalog.path());
      System.out.printf("SEPOMEX importado desde %s: estados=%d municipios=%d asentamientos=%d descartados=%d duplicados=%d errores=%d tiempo=%s%n",
          catalog.description(), summary.states(), summary.municipalities(), summary.settlements(), summary.discarded(), summary.duplicates(), summary.errors(), summary.elapsed());
      SpringApplication.exit(context, () -> 0);
    } catch (Exception exception) {
      throw new IllegalStateException("No fue posible importar el catalogo SEPOMEX", exception);
    } finally {
      if (catalog != null) try { catalog.deleteIfTemporary(); } catch (Exception cleanupError) { System.err.println("No se pudo eliminar el archivo temporal SEPOMEX: " + cleanupError.getMessage()); }
    }
  }
}
