package com.taller.recepcion.common;

import java.util.Locale;
import org.springframework.stereotype.Component;

/** Canonical persistence representation for user-entered data. */
@Component
public class DataNormalizer {
  public String text(String value) { return value == null ? null : value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT); }
  public String email(String value) { return text(value); }
  public String upper(String value) { String cleaned = text(value); return cleaned == null ? null : cleaned.toUpperCase(Locale.ROOT); }
  public String phone(String value) { return value == null ? "" : value.replaceAll("\\D", ""); }
  public String optionalPhone(String value) { String result = phone(value); return result.isBlank() ? null : result; }
}
