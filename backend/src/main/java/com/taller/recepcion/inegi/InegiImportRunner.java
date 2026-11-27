package com.taller.recepcion.inegi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component @Order(Ordered.LOWEST_PRECEDENCE)
public class InegiImportRunner implements ApplicationRunner {
  private final InegiCatalogImporter importer; private final boolean enabled; private final String state; private final ConfigurableApplicationContext context;
  public InegiImportRunner(InegiCatalogImporter importer, @Value("${app.inegi.import.enabled:false}") boolean enabled, @Value("${app.inegi.import.state:}") String state, ConfigurableApplicationContext context) { this.importer = importer; this.enabled = enabled; this.state = state; this.context = context; }
  @Override public void run(ApplicationArguments args) throws Exception { if (!enabled && !args.containsOption("app.inegi.import.enabled")) return; InegiCatalogImporter.Summary s = importer.importCatalog(state); System.out.printf("INEGI importado: localidades=%d vialidades=%d duplicados=%d descartados=%d errores=%d tiempo=%s%n", s.localities(), s.streets(), s.duplicates(), s.discarded(), s.errors(), s.elapsed()); SpringApplication.exit(context, () -> 0); }
}
