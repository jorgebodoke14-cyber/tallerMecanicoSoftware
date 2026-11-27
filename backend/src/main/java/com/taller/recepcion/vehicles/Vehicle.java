package com.taller.recepcion.vehicles;
import com.taller.recepcion.clients.Client;
import com.taller.recepcion.status.StatusCatalog;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="vehicles",uniqueConstraints={@UniqueConstraint(name="uk_vehicle_vin",columnNames="vin"),@UniqueConstraint(name="uk_vehicle_serial",columnNames="serial_number")})
public class Vehicle {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="client_id",nullable=false) private Client client;
 @ManyToOne(optional=false) @JoinColumn(name="vehicle_catalog_id",nullable=false) private VehicleCatalog catalog;
 @Column(nullable=false,length=17) private String vin; @Column(nullable=false,length=20) private String plate;
 @Column(nullable=false,length=120) private String brand; @Column(nullable=false,length=180) private String model; @Column(length=240) private String version; @Column(name="model_year",nullable=false) private Integer modelYear; @Column(nullable=false,length=80) private String color; private Long mileage; @Column(name="serial_number",nullable=false,length=120) private String serialNumber;
 @ManyToOne(optional=false) @JoinColumn(name="status_id",nullable=false) private StatusCatalog status; @Column(nullable=false) private Instant createdAt; @Column(nullable=false) private Instant updatedAt;
 @PrePersist void created(){createdAt=Instant.now();updatedAt=createdAt;} @PreUpdate void updated(){updatedAt=Instant.now();}
 public Long getId(){return id;} public Client getClient(){return client;} public void setClient(Client v){client=v;} public VehicleCatalog getCatalog(){return catalog;} public void setCatalog(VehicleCatalog v){catalog=v;} public String getVin(){return vin;} public void setVin(String v){vin=v;} public String getPlate(){return plate;} public void setPlate(String v){plate=v;} public String getBrand(){return brand;} public void setBrand(String v){brand=v;} public String getModel(){return model;} public void setModel(String v){model=v;} public String getVersion(){return version;} public void setVersion(String v){version=v;} public Integer getModelYear(){return modelYear;} public void setModelYear(Integer v){modelYear=v;} public String getColor(){return color;} public void setColor(String v){color=v;} public Long getMileage(){return mileage;} public void setMileage(Long v){mileage=v;} public String getSerialNumber(){return serialNumber;} public void setSerialNumber(String v){serialNumber=v;} public StatusCatalog getStatus(){return status;} public void setStatus(StatusCatalog v){status=v;}
}
