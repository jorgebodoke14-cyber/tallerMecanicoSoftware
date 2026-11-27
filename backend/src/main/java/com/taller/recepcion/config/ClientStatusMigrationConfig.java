package com.taller.recepcion.config;

import java.util.Locale;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class ClientStatusMigrationConfig {
  @Bean @Order(100) CommandLineRunner migrateClientStatuses(JdbcTemplate jdbc) { return args -> {
    // Existing installations still have the former enum-backed `status` column. New rows use only status_id.
    try {
      jdbc.update("update clients c join status_catalog s on upper(c.status)=s.str_value set c.status_id=s.id where c.status_id is null and c.status is not null");
      jdbc.update("update clients c join status_catalog s on s.str_value='ACTIVO' set c.status_id=s.id where c.status_id is null");
    } catch (Exception ignored) { /* Fresh schemas have no legacy status column; Hibernate assigns new rows normally. */ }
  }; }
}
