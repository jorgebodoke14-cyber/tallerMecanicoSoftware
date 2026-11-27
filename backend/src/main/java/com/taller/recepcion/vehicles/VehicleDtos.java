package com.taller.recepcion.vehicles;
import java.util.List;
public final class VehicleDtos { private VehicleDtos(){}
 public record CatalogResponse(Long id,String manufacturer,String brand,String model,String version,String source){static CatalogResponse from(VehicleCatalog v){return new CatalogResponse(v.getId(),v.getManufacturer(),v.getBrand(),v.getModel(),v.getVersion(),v.getSource());}}
 public record RegistrationRequest(Long vehicleCatalogId,String brand,String vin,String plate,String color,Long mileage,String serialNumber,Integer modelYear){}
 public record UpdateRequest(String vin,String plate,String color,Long mileage,String serialNumber,Integer modelYear){}
 public record Response(Long id,Long clientId,String clientName,String brand,String model,String version,Integer modelYear,String vin,String plate,String color,Long mileage,String serialNumber,String status){static Response from(Vehicle v){return new Response(v.getId(),v.getClient().getId(),v.getClient().getFullName(),v.getBrand(),v.getModel(),v.getVersion(),v.getModelYear(),v.getVin(),v.getPlate(),v.getColor(),v.getMileage(),v.getSerialNumber(),v.getStatus().getValue());}}
}
