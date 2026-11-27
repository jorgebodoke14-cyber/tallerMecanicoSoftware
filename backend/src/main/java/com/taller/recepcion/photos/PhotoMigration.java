package com.taller.recepcion.photos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.stream.Stream;

/** Copies photos under their existing keys without changing database references or source files. */
final class PhotoMigration {
  interface Destination {
    byte[] read(String key);
    void create(String key, byte[] bytes, String contentType);
  }
  record Result(int copied, int alreadyPresent, int rejected) {}

  static Result copy(Path directory, Destination destination) throws IOException {
    if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS)) throw new IllegalArgumentException("Directorio de fotos no disponible");
    int copied = 0, present = 0, rejected = 0;
    try (Stream<Path> paths = Files.list(directory)) {
      for (Path file : paths.toList()) {
        String key = file.getFileName().toString();
        if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || !key.matches("[A-Za-z0-9_-]+\\.(jpg|jpeg|png|webp)") || Files.size(file) > PhotoValidator.MAX_BYTES) { rejected++; continue; }
        byte[] source = Files.readAllBytes(file);
        PhotoType detected = PhotoValidator.detect(source);
        if (detected == null || !(key.endsWith("." + detected.extension()) || (detected == PhotoType.JPEG && key.endsWith(".jpeg")))) { rejected++; continue; }
        byte[] remote = destination.read(key);
        if (remote != null) {
          if (!Arrays.equals(digest(source), digest(remote))) throw new IllegalStateException("Una clave existente tiene contenido diferente; migración detenida");
          present++;
          continue;
        }
        String mime = detected.mimeType();
        destination.create(key, source, mime);
        remote = destination.read(key);
        if (remote == null || !Arrays.equals(digest(source), digest(remote))) throw new IllegalStateException("No se pudo verificar la integridad del objeto; migración detenida");
        copied++;
      }
    }
    return new Result(copied, present, rejected);
  }

  private static byte[] digest(byte[] bytes) {
    try { return MessageDigest.getInstance("SHA-256").digest(bytes); }
    catch (NoSuchAlgorithmException exception) { throw new IllegalStateException(exception); }
  }
}
