package com.taller.recepcion.status;

import jakarta.persistence.*;

@Entity
@Table(name = "status_catalog", uniqueConstraints = @UniqueConstraint(name = "uk_status_catalog_value", columnNames = "str_value"))
public class StatusCatalog {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(name = "str_value", nullable = false, length = 48) private String value;
  @Column(name = "str_description", nullable = false, length = 180) private String description;
  public Long getId(){return id;} public String getValue(){return value;} public void setValue(String value){this.value=value;}
  public String getDescription(){return description;} public void setDescription(String description){this.description=description;}
}
