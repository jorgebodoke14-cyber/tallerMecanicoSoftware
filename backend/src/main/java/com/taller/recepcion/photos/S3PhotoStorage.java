package com.taller.recepcion.photos;

import java.io.IOException;
import java.net.URI;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
@ConditionalOnProperty(name="app.storage.type", havingValue="s3")
public class S3PhotoStorage implements PhotoStorage, AutoCloseable {
  private static final Logger LOG = LoggerFactory.getLogger(S3PhotoStorage.class);
  private final S3Client client;
  private final String bucket;

  public S3PhotoStorage(@Value("${BUCKET}") String bucket, @Value("${ENDPOINT}") String endpoint,
      @Value("${REGION}") String region, @Value("${ACCESS_KEY_ID}") String accessKey,
      @Value("${SECRET_ACCESS_KEY}") String secretKey,
      @Value("${app.storage.s3-path-style:false}") boolean pathStyle) {
    URI uri = URI.create(endpoint);
    if (!"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) throw new IllegalArgumentException("El endpoint del almacenamiento debe usar HTTPS");
    if (bucket.isBlank() || region.isBlank() || accessKey.isBlank() || secretKey.isBlank()) throw new IllegalArgumentException("Falta configuración del almacenamiento");
    this.bucket = bucket;
    this.client = S3Client.builder().endpointOverride(uri).region(Region.of(region))
        .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey)))
        .forcePathStyle(pathStyle).build();
  }

  @Override public StoredPhoto store(MultipartFile file, PhotoType type) {
    String key = UUID.randomUUID() + "." + type.extension();
    try (var input = file.getInputStream()) {
      client.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(type.mimeType()).build(),
          RequestBody.fromInputStream(input, file.getSize()));
    } catch (IOException exception) { throw new IllegalStateException("No fue posible guardar la fotografia", exception); }
    PhotoTransactionCleanup.onRollback(() -> {
      try { client.deleteObject(request -> request.bucket(bucket).key(key)); }
      catch (RuntimeException exception) { LOG.warn("No fue posible limpiar una fotografía tras revertir la transacción"); }
    });
    return new StoredPhoto(key, type.mimeType());
  }

  @Override public byte[] load(String key) {
    if (key == null || !key.matches("[A-Za-z0-9_-]+\\.(jpg|jpeg|png|webp)")) throw new IllegalArgumentException("Fotografia no encontrada");
    return client.getObjectAsBytes(GetObjectRequest.builder().bucket(bucket).key(key).build()).asByteArray();
  }

  @Override public void close() { client.close(); }
}
