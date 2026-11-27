package com.taller.recepcion.clients;

import java.security.Principal;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController @RequestMapping("/api/clients")
public class ClientController {
  private final ClientFacade facade; public ClientController(ClientFacade facade){this.facade=facade;}
  @PostMapping(consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public ResponseEntity<ClientResponse> register(Principal p,@RequestParam Map<String,String> fields,@RequestParam MultipartFile photo){return ResponseEntity.status(201).body(facade.register(p.getName(),request(fields,photo)));}
  @GetMapping public ClientPageResponse list(Principal p,@RequestParam(required=false) Long workshopId,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size,@RequestParam(defaultValue="asc")String sortDirection){return facade.list(p.getName(),workshopId,page,size,sortDirection);}
  @PatchMapping(value="/{id}",consumes=MediaType.MULTIPART_FORM_DATA_VALUE) public ClientResponse update(Principal p,@PathVariable Long id,@RequestParam Map<String,String> fields,@RequestParam(required=false) MultipartFile photo){return facade.update(p.getName(),id,request(fields,photo));}
  @PatchMapping("/{id}/suspend") public ClientResponse suspend(Principal p,@PathVariable Long id){return facade.suspend(p.getName(),id);}
  @PatchMapping("/{id}/reactivate") public ClientResponse reactivate(Principal p,@PathVariable Long id){return facade.reactivate(p.getName(),id);}
  private ClientRegistrationRequest request(Map<String,String> f, MultipartFile photo){Long branchId=parseLong(f.get("branchId"));ClientRegistrationRequest r=new ClientRegistrationRequest(null,f.get("alternateContactName"),null,date(f.get("birthDate")),f.get("personalPhone"),f.get("workPhone"),f.get("email"),f.get("workEmail"),f.get("street"),f.get("streetType"),f.get("streetCode"),f.get("streetSource"),f.get("exteriorNumber"),f.get("interiorNumber"),f.get("neighborhood"),f.get("municipality"),f.get("state"),f.get("postalCode"),f.get("stateCode"),f.get("municipalityCode"),f.get("settlementId"),photo);return r.setIdentity(f.get("firstName"),f.get("paternalSurname"),f.get("maternalSurname"),f.get("curp"),f.get("rfc")).setBranchId(branchId);}
  private static LocalDate date(String value){try{return value==null||value.isBlank()?null:LocalDate.parse(value);}catch(Exception e){throw new IllegalArgumentException("La fecha de nacimiento no es valida");}} private static Long parseLong(String value){try{return value==null||value.isBlank()?null:Long.valueOf(value);}catch(NumberFormatException e){throw new IllegalArgumentException("El taller seleccionado no es valido");}}
}
