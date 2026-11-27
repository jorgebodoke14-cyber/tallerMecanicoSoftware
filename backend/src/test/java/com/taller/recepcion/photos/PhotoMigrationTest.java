package com.taller.recepcion.photos;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PhotoMigrationTest {
  private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4e, 0x47, 0, 0, 0, 0};
  @TempDir Path directory;
  private final Map<String, byte[]> objects = new HashMap<>();
  private final PhotoMigration.Destination destination = new PhotoMigration.Destination() {
    public byte[] read(String key) { return objects.get(key); }
    public void create(String key, byte[] bytes, String mime) { assertNull(objects.putIfAbsent(key, bytes.clone())); }
  };

  @Test void repeatsWithoutOverwritingAndPreservesLocalFiles() throws Exception {
    Path source = directory.resolve("fake-123.png");
    Files.write(source, PNG);
    assertEquals(new PhotoMigration.Result(1, 0, 0), PhotoMigration.copy(directory, destination));
    assertEquals(new PhotoMigration.Result(0, 1, 0), PhotoMigration.copy(directory, destination));
    assertArrayEquals(PNG, Files.readAllBytes(source));
  }

  @Test void rejectsConflictingContentWithoutOverwrite() throws Exception {
    Files.write(directory.resolve("fake.png"), PNG);
    objects.put("fake.png", new byte[] {2});
    assertThrows(IllegalStateException.class, () -> PhotoMigration.copy(directory, destination));
    assertArrayEquals(new byte[] {2}, objects.get("fake.png"));
  }

  @Test void rejectsLinksAndUnexpectedFiles() throws Exception {
    Files.write(directory.resolve("secret.txt"), new byte[] {1});
    Files.createSymbolicLink(directory.resolve("fake.png"), directory.resolve("secret.txt"));
    assertEquals(new PhotoMigration.Result(0, 0, 2), PhotoMigration.copy(directory, destination));
    assertTrue(objects.isEmpty());
  }

  @Test void detectsCorruptUpload() throws Exception {
    Files.write(directory.resolve("fake.png"), PNG);
    PhotoMigration.Destination corrupted = new PhotoMigration.Destination() {
      boolean uploaded;
      public byte[] read(String key) { return uploaded ? new byte[] {2} : null; }
      public void create(String key, byte[] bytes, String mime) { uploaded = true; }
    };
    assertThrows(IllegalStateException.class, () -> PhotoMigration.copy(directory, corrupted));
  }
}
