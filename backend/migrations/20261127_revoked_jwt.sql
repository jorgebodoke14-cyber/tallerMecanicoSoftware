-- Aplicar de forma controlada antes de activar la revocación con ddl-auto=validate.
-- Contiene solo huellas SHA-256 y vencimientos; nunca tokens completos.
CREATE TABLE IF NOT EXISTS revoked_jwt (
  token_hash VARCHAR(64) NOT NULL,
  expires_at DATETIME(6) NOT NULL,
  PRIMARY KEY (token_hash),
  INDEX idx_revoked_jwt_expires (expires_at)
);
