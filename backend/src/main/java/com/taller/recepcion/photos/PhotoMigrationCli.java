package com.taller.recepcion.photos;

import java.net.URI;
import java.nio.file.Path;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

/** One-shot migration, only run after approval to transfer the data in the source directory. */
public final class PhotoMigrationCli {
  private PhotoMigrationCli() {}
  public static void main(String[] args) throws Exception {
    if (args.length != 2 || !"--execute".equals(args[0])) throw new IllegalArgumentException("Uso: --execute <directorio-de-fotos>; requiere autorización para transferir datos");
    String bucket = required("BUCKET");
    URI endpoint = URI.create(required("ENDPOINT"));
    if (!"https".equalsIgnoreCase(endpoint.getScheme()) || endpoint.getHost() == null) throw new IllegalArgumentException("El endpoint debe usar HTTPS");
    try (S3Client client = S3Client.builder().endpointOverride(endpoint).region(Region.of(required("REGION")))
        .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(required("ACCESS_KEY_ID"), required("SECRET_ACCESS_KEY"))))
        .forcePathStyle(Boolean.parseBoolean(System.getenv().getOrDefault("PHOTO_S3_PATH_STYLE", "false"))).build()) {
      PhotoMigration.Result result = PhotoMigration.copy(Path.of(args[1]), new PhotoMigration.Destination() {
        @Override public byte[] read(String key) {
          try { return client.getObjectAsBytes(GetObjectRequest.builder().bucket(bucket).key(key).build()).asByteArray(); }
          catch (S3Exception exception) { if (exception.statusCode() == 404) return null; throw exception; }
        }
        @Override public void create(String key, byte[] bytes, String mime) {
          client.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(mime).ifNoneMatch("*").build(), RequestBody.fromBytes(bytes));
        }
      });
      System.out.printf("Copiadas: %d; ya verificadas: %d; rechazadas: %d%n", result.copied(), result.alreadyPresent(), result.rejected());
      if (result.rejected() > 0) throw new IllegalStateException("Hay archivos sin migrar; revisar antes del cambio de proveedor");
    }
  }
  private static String required(String name) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) throw new IllegalArgumentException("Falta una variable de configuración requerida: " + name);
    return value;
  }
}
