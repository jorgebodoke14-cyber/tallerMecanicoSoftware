package com.taller.recepcion.vehicles;
import java.security.Principal;import java.util.List;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
@RestController public class VehicleController {private final VehicleFacade facade;public VehicleController(VehicleFacade facade){this.facade=facade;}
 @GetMapping("/api/vehicle-catalog/search") public List<VehicleDtos.CatalogResponse> search(Principal p,@RequestParam String q,@RequestParam(defaultValue="20")int limit){return facade.search(p.getName(),q,limit);}
 @GetMapping("/api/clients/{clientId}/vehicles") public List<VehicleDtos.Response> list(Principal p,@PathVariable Long clientId){return facade.list(p.getName(),clientId);}
 @GetMapping("/api/vehicles") public List<VehicleDtos.Response> find(Principal p,@RequestParam String q){return facade.find(p.getName(),q);}
 @PutMapping("/api/vehicles/{id}") public VehicleDtos.Response update(Principal p,@PathVariable Long id,@RequestBody VehicleDtos.UpdateRequest request){return facade.update(p.getName(),id,request);}
 @PostMapping("/api/clients/{clientId}/vehicles") public ResponseEntity<VehicleDtos.Response> register(Principal p,@PathVariable Long clientId,@RequestBody VehicleDtos.RegistrationRequest request){return ResponseEntity.status(201).body(facade.register(p.getName(),clientId,request));}}
