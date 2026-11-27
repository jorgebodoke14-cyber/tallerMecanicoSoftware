package com.taller.recepcion.status;

import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/statuses")
public class StatusCatalogController {
  private final StatusCatalogFacade facade; public StatusCatalogController(StatusCatalogFacade facade){this.facade=facade;}
  @GetMapping public List<StatusDtos.Response> list(Principal principal){return facade.list(principal.getName());}
  @PostMapping public ResponseEntity<StatusDtos.Response> create(Principal principal,@RequestBody StatusDtos.Request request){return ResponseEntity.status(201).body(facade.create(principal.getName(),request));}
  @PatchMapping("/{id}") public StatusDtos.Response update(Principal principal,@PathVariable Long id,@RequestBody StatusDtos.Request request){return facade.update(principal.getName(),id,request);}
  @DeleteMapping("/{id}") public ResponseEntity<Void> delete(Principal principal,@PathVariable Long id){facade.delete(principal.getName(),id);return ResponseEntity.noContent().build();}
}
