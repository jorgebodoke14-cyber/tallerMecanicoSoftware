package com.taller.recepcion.config;

import com.taller.recepcion.status.StatusCatalog;
import com.taller.recepcion.status.StatusCatalogRepository;
import java.util.Map;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StatusCatalogSeedConfig {
  @Bean CommandLineRunner seedStatusCatalog(StatusCatalogRepository statuses){return args->{
    for(var entry:Map.of("ACTIVO","Cliente o vehículo operativo","SUSPENDIDO","Operación suspendida","CANCELADO","Ciclo de vida cancelado","ACTUALIZADO","Estatus disponible para procesos explícitos","ELIMINADO","Baja lógica sin eliminación física").entrySet()){
      if(statuses.findByValueIgnoreCase(entry.getKey()).isEmpty()){StatusCatalog status=new StatusCatalog();status.setValue(entry.getKey());status.setDescription(entry.getValue());statuses.save(status);}
    }
  };}
}
