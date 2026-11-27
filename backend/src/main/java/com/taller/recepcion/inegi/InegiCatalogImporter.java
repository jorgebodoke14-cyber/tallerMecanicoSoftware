package com.taller.recepcion.inegi;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taller.recepcion.postal.PostalMunicipality;
import com.taller.recepcion.postal.PostalMunicipalityRepository;
import com.taller.recepcion.postal.importer.SepomexCatalogParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

/** Explicitly snapshots INEGI's official tabular catalog into MySQL; runtime never calls INEGI. */
@Service
public class InegiCatalogImporter {
  private static final String BASE = "https://gaia.inegi.org.mx/wscatgeo/v2";
  private static final int BATCH_SIZE = 500;
  private static final String UPSERT_LOCALITY = "INSERT INTO inegi_localities (state_code, municipality_code, locality_code, name, scope) VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE name = VALUES(name), scope = VALUES(scope)";
  private static final String UPSERT_STREET = "INSERT INTO inegi_streets (id, state_code, municipality_code, locality_code, street_code, name, normalized_name, street_type, scope) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE name = VALUES(name), normalized_name = VALUES(normalized_name), street_type = VALUES(street_type), scope = VALUES(scope)";
  private final PostalMunicipalityRepository municipalities;
  private final JdbcTemplate jdbc;
  private final ObjectMapper json;
  private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(20)).build();
  public InegiCatalogImporter(PostalMunicipalityRepository municipalities, JdbcTemplate jdbc, ObjectMapper json) { this.municipalities = municipalities; this.jdbc = jdbc; this.json = json; }

  public Summary importCatalog(String onlyState) throws Exception {
    Instant started = Instant.now(); int localityCount = 0, streetCount = 0, discarded = 0, errors = 0;
    String currentState = null;
    for (PostalMunicipality municipality : municipalities.findAll()) {
      String state = municipality.getId().getStateCode(); if (onlyState != null && !onlyState.isBlank() && !onlyState.equals(state)) continue;
      if (!state.equals(currentState)) {
        currentState = state;
        System.out.printf("INEGI: iniciando entidad %s%n", state);
        if (onlyState != null && !onlyState.isBlank()) {
          jdbc.update("DELETE FROM inegi_streets WHERE state_code = ?", state);
          jdbc.update("DELETE FROM inegi_localities WHERE state_code = ?", state);
        }
      }
      String mun = municipality.getId().getMunicipalityCode();
      try {
        MunicipalitySummary imported = importMunicipality(state, mun);
        localityCount += imported.localities(); streetCount += imported.streets(); discarded += imported.discarded();
      } catch (Exception exception) {
        errors++;
        System.err.printf("INEGI: fallo entidad=%s municipio=%s: %s%n", state, mun, exception.getMessage());
      }
    }
    if (errors > 0) throw new IllegalStateException("La importacion INEGI termino con " + errors + " municipios fallidos");
    return new Summary(localityCount, streetCount, 0, discarded, errors, Duration.between(started, Instant.now()));
  }

  private MunicipalitySummary importMunicipality(String state, String municipality) throws Exception {
    JsonNode localityData = fetch("/localidades/" + state + "/" + municipality).path("datos");
    int localities = 0, streets = 0, discarded = 0;
    List<Object[]> localityBatch = new ArrayList<>(BATCH_SIZE);
    for (JsonNode item : localityData) {
      String locality = text(item, "cve_loc");
      if (locality.isBlank()) { discarded++; continue; }
      localityBatch.add(new Object[] {state, municipality, locality, text(item, "nomgeo"), text(item, "ambito")});
      if (localityBatch.size() == BATCH_SIZE) { jdbc.batchUpdate(UPSERT_LOCALITY, localityBatch); localityBatch.clear(); }
      localities++;
    }
    if (!localityBatch.isEmpty()) jdbc.batchUpdate(UPSERT_LOCALITY, localityBatch);
    JsonNode streetData = fetch("/vialidades/" + state + "/" + municipality).path("datos");
    List<Object[]> streetBatch = new ArrayList<>(BATCH_SIZE);
    for (JsonNode item : streetData) {
      String locality = text(item, "cve_loc"), code = text(item, "cvevial"), name = text(item, "nomvial");
      if (locality.isBlank() || code.isBlank() || name.isBlank()) { discarded++; continue; }
      StreetRow row = new StreetRow(stableId(state + "|" + municipality + "|" + locality + "|" + code + "|" + text(item, "tipovial") + "|" + name), state, municipality, locality, code, name, SepomexCatalogParser.normalize(name), text(item, "tipovial"), text(item, "ambito"));
      streetBatch.add(new Object[] {row.id, row.state, row.municipality, row.locality, row.code, row.name, row.normalized, row.type, row.scope});
      if (streetBatch.size() == BATCH_SIZE) { jdbc.batchUpdate(UPSERT_STREET, streetBatch); streetBatch.clear(); }
      streets++;
    }
    if (!streetBatch.isEmpty()) jdbc.batchUpdate(UPSERT_STREET, streetBatch);
    return new MunicipalitySummary(localities, streets, discarded);
  }

  private JsonNode fetch(String path) throws Exception {
    Exception last = null;
    for (int attempt = 1; attempt <= 3; attempt++) {
      try {
        HttpResponse<String> response = http.send(HttpRequest.newBuilder(URI.create(BASE + path)).timeout(Duration.ofSeconds(45)).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (response.statusCode() / 100 == 2) return json.readTree(response.body());
        last = new IllegalStateException("INEGI respondio " + response.statusCode());
      } catch (Exception exception) { last = exception; }
      Thread.sleep(Duration.ofSeconds(attempt).toMillis());
    }
    throw last;
  }
  private static String text(JsonNode item, String field) { return item.path(field).asText("").trim(); }
  private static String stableId(String value) throws Exception { byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)); StringBuilder result = new StringBuilder(64); for (byte b : digest) result.append(String.format("%02x", b)); return result.toString(); }
  private record StreetRow(String id, String state, String municipality, String locality, String code, String name, String normalized, String type, String scope) {}
  private record MunicipalitySummary(int localities, int streets, int discarded) {}
  public record Summary(int localities, int streets, int duplicates, int discarded, int errors, Duration elapsed) {}
}
