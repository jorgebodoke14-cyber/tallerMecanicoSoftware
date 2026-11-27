package com.taller.recepcion.postal.importer;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.springframework.stereotype.Component;

/** Resolves an explicit local file or downloads SEPOMEX only for an explicit import run. */
@Component
public class SepomexCatalogSource {
  private final HttpClient client = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(30))
      .followRedirects(HttpClient.Redirect.NORMAL)
      .build();

  public Source resolve(String importFile, String sourceUrl) throws IOException, InterruptedException {
    if (importFile != null && !importFile.isBlank()) {
      Path localFile = Path.of(importFile).toAbsolutePath().normalize();
      if (Files.isRegularFile(localFile)) return new Source(localFile, false, localFile.toString());
      System.err.printf("El archivo local SEPOMEX no existe (%s); se usara la fuente oficial configurada.%n", localFile);
    }
    Path download = Files.createTempFile("sepomex-cp-", ".txt");
    HttpRequest request = HttpRequest.newBuilder(URI.create(sourceUrl))
        .timeout(Duration.ofMinutes(3))
        .header("Accept", "text/plain,*/*")
        .GET()
        .build();
    try {
      HttpResponse<Path> response = client.send(request, HttpResponse.BodyHandlers.ofFile(download));
      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new IOException("La descarga SEPOMEX respondio HTTP " + response.statusCode());
      }
      if (Files.size(download) == 0) throw new IOException("La descarga SEPOMEX esta vacia");
      return new Source(download, true, sourceUrl);
    } catch (IOException | InterruptedException | RuntimeException exception) {
      Files.deleteIfExists(download);
      throw exception;
    }
  }

  public record Source(Path path, boolean temporary, String description) {
    public void deleteIfTemporary() throws IOException { if (temporary) Files.deleteIfExists(path); }
  }
}
