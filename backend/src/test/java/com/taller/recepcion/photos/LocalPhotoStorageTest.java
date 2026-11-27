package com.taller.recepcion.photos;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

class LocalPhotoStorageTest {
  @TempDir Path directory;

  @Test void rollbackRemovesNewPhotoAndCommitKeepsIt() throws Exception {
    var storage = new LocalPhotoStorage(directory.toString());
    var photo = new MockMultipartFile("photo", "photo.png", "image/png", new byte[] {1, 2, 3});
    TransactionSynchronizationManager.initSynchronization();
    try {
      var stored = storage.store(photo, PhotoType.PNG);
      assertArrayEquals(photo.getBytes(), storage.load(stored.storageKey()));
      var callbacks = TransactionSynchronizationManager.getSynchronizations();
      callbacks.forEach(callback -> callback.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
      assertFalse(Files.exists(directory.resolve(stored.storageKey())));
    } finally { TransactionSynchronizationManager.clearSynchronization(); }
    TransactionSynchronizationManager.initSynchronization();
    try {
      var stored = storage.store(photo, PhotoType.PNG);
      TransactionSynchronizationManager.getSynchronizations().forEach(callback -> callback.afterCompletion(TransactionSynchronization.STATUS_COMMITTED));
      assertArrayEquals(photo.getBytes(), storage.load(stored.storageKey()));
    } finally { TransactionSynchronizationManager.clearSynchronization(); }
  }

  @Test void rejectsTraversalKeys() {
    var storage = new LocalPhotoStorage(directory.toString());
    assertThrows(IllegalArgumentException.class, () -> storage.load("../private.png"));
  }
}
