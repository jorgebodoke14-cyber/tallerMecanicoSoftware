package com.taller.recepcion.vehicles;

import jakarta.persistence.*;

@Entity @Table(name="vehicle_catalog", indexes={@Index(name="ix_vehicle_catalog_search",columnList="normalized_search_text"),@Index(name="ix_vehicle_catalog_brand_model",columnList="brand,model")})
public class VehicleCatalog {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  @Column(name="official_key",nullable=false,unique=true,length=120) private String officialKey;
  @Column(name="company_code",length=12) private String companyCode;
  @Column(length=140) private String manufacturer;
  @Column(length=120) private String brand;
  @Column(name="model_code",length=12) private String modelCode;
  @Column(nullable=false,length=180) private String model;
  @Column(name="version_code",length=12) private String versionCode;
  @Column(length=240) private String version;
  @Column(name="vehicle_type",length=120) private String vehicleType;
  @Column(nullable=false,length=48) private String source;
  @Column(name="source_version",length=80) private String sourceVersion;
  @Column(name="normalized_search_text",nullable=false,length=700) private String normalizedSearchText;
  public Long getId(){return id;} public String getOfficialKey(){return officialKey;} public void setOfficialKey(String v){officialKey=v;} public String getCompanyCode(){return companyCode;} public void setCompanyCode(String v){companyCode=v;} public String getManufacturer(){return manufacturer;} public void setManufacturer(String v){manufacturer=v;} public String getBrand(){return brand;} public void setBrand(String v){brand=v;} public String getModelCode(){return modelCode;} public void setModelCode(String v){modelCode=v;} public String getModel(){return model;} public void setModel(String v){model=v;} public String getVersionCode(){return versionCode;} public void setVersionCode(String v){versionCode=v;} public String getVersion(){return version;} public void setVersion(String v){version=v;} public String getVehicleType(){return vehicleType;} public void setVehicleType(String v){vehicleType=v;} public String getSource(){return source;} public void setSource(String v){source=v;} public String getSourceVersion(){return sourceVersion;} public void setSourceVersion(String v){sourceVersion=v;} public String getNormalizedSearchText(){return normalizedSearchText;} public void setNormalizedSearchText(String v){normalizedSearchText=v;}
}
