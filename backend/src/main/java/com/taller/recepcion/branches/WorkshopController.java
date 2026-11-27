package com.taller.recepcion.branches;

import java.security.Principal;
import com.taller.recepcion.address.StructuredAddress;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/workshops")
public class WorkshopController {
  private final WorkshopFacade facade;
  public WorkshopController(WorkshopFacade facade) { this.facade = facade; }
  @GetMapping public List<WorkshopResponse> list(Principal principal) { return facade.list(principal.getName()); }
  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<WorkshopResponse> create(Principal principal, @RequestParam Map<String, String> fields, @RequestParam MultipartFile photo) {
    StructuredAddress address = new StructuredAddress(fields.get("street"), fields.get("streetType"), fields.get("streetCode"), fields.get("streetSource"),
        fields.get("exteriorNumber"), fields.get("interiorNumber"), fields.get("postalCode"), fields.get("stateCode"), fields.get("municipalityCode"), fields.get("settlementId"));
    WorkshopRegistrationRequest request = new WorkshopRegistrationRequest(fields.get("name"), fields.get("legalName"), fields.get("phone"), fields.get("rfc"), fields.get("email"), address);
    return ResponseEntity.status(201).body(facade.create(principal.getName(), request, photo));
  }
}
