package com.taller.recepcion.vehicles;

import java.io.BufferedReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Imports the text layer of the official SAT Anexo 15; no runtime network access is used. */
@Service
public class VehicleCatalogImportService {
  private static final Pattern COMPANY = Pattern.compile("^\\s*Clave\\s+Empresa\\s+(\\d+)\\s*:\\s*(.+)$");
  private static final Pattern MODEL = Pattern.compile("^\\s*Modelo\\s+([0-9A-Z]+)\\s*:\\s*(.+)$");
  private static final Pattern VERSION = Pattern.compile("^\\s*(\\d{7})\\s+Versi[oó]n\\s+(\\d+)\\s*:\\s*(.+)$");
  private static final Pattern VERSION_CONTINUED = Pattern.compile("^\\s*(\\d{7})\\s+(\\d+)\\s*:\\s*(.+)$");
  private final JdbcTemplate jdbc;

  public VehicleCatalogImportService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

  @Transactional
  public int importSatText(Path textFile, String sourceVersion) throws Exception {
    List<SatEntry> entries = parseSatText(textFile);
    if (entries.isEmpty()) throw new IllegalArgumentException("No se detectaron claves vehiculares en el Anexo 15");
    jdbc.batchUpdate("""
        insert into vehicle_catalog (official_key, company_code, manufacturer, brand, model_code, model, version_code, version, source, source_version, normalized_search_text)
        values (?, ?, ?, null, ?, ?, ?, ?, 'SAT_ANEXO_15', ?, ?)
        on duplicate key update company_code=values(company_code), manufacturer=values(manufacturer), model_code=values(model_code), model=values(model), version_code=values(version_code), version=values(version), source=values(source), source_version=values(source_version), normalized_search_text=values(normalized_search_text)
        """, entries, 500, (statement, entry) -> {
      statement.setString(1, entry.officialKey()); statement.setString(2, entry.companyCode()); statement.setString(3, entry.manufacturer());
      statement.setString(4, entry.modelCode()); statement.setString(5, entry.model()); statement.setString(6, entry.versionCode());
      statement.setString(7, entry.version()); statement.setString(8, sourceVersion); statement.setString(9, normalized(entry.manufacturer() + " " + entry.model() + " " + entry.version()));
    });
    return entries.size();
  }

  public List<SatEntry> parseSatText(Path textFile) throws Exception {
    try (BufferedReader reader = Files.newBufferedReader(textFile)) { return parseSatLines(reader.lines().toList()); }
  }

  List<SatEntry> parseSatLines(List<String> lines) {
    List<SatEntry> entries = new ArrayList<>(); String companyCode = null, manufacturer = null, modelCode = null, model = null;
    boolean previousWasVersion = false;
    for (String raw : lines) {
      String line = raw.replace('\f', ' ').trim(); Matcher company = COMPANY.matcher(line), vehicleModel = MODEL.matcher(line), version = VERSION.matcher(line), continued = VERSION_CONTINUED.matcher(line);
      if (company.matches()) { companyCode = company.group(1); manufacturer = clean(company.group(2)); modelCode = null; model = null; previousWasVersion = false; continue; }
      if (vehicleModel.matches()) { modelCode = vehicleModel.group(1); model = clean(vehicleModel.group(2)); previousWasVersion = false; continue; }
      if ((version.matches() || continued.matches()) && manufacturer != null && model != null) {
        String officialKey = (version.matches() ? version.group(1) : continued.group(1)); String versionCode = version.matches() ? version.group(2) : continued.group(2); String description = version.matches() ? version.group(3) : continued.group(3);
        entries.add(new SatEntry(officialKey, companyCode, manufacturer, modelCode, model, versionCode, clean(description))); previousWasVersion = true; continue;
      }
      if (previousWasVersion && raw.length() <= 180 && lastVersionFits(entries, line)
          && raw.matches("^\\s{8,}\\S.*") && !line.matches("^(NOTA|Página|Clave|Modelo|Versi[oó]n|Adicionada|Modificada).*")) {
        SatEntry last = entries.removeLast(); entries.add(last.withVersion(clean(last.version() + " " + line))); continue;
      }
      previousWasVersion = false;
    }
    return entries;
  }

  record SatEntry(String officialKey, String companyCode, String manufacturer, String modelCode, String model, String versionCode, String version) { SatEntry withVersion(String value) { return new SatEntry(officialKey, companyCode, manufacturer, modelCode, model, versionCode, value); } }
  private static boolean lastVersionFits(List<SatEntry> entries, String continuation) { return !entries.isEmpty() && entries.getLast().version().length() + continuation.length() + 1 <= 240; }
  private static String clean(String value) { return value.trim().replaceAll("\\s+", " "); }
  private static String normalized(String value) { return Normalizer.normalize(clean(value), Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT); }
}
