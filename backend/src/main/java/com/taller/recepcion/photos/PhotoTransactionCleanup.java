package com.taller.recepcion.photos;

import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

final class PhotoTransactionCleanup {
  private PhotoTransactionCleanup() {}

  static void onRollback(Runnable cleanup) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
        @Override public void afterCompletion(int status) {
          if (status == STATUS_ROLLED_BACK) cleanup.run();
        }
      });
    }
  }
}
