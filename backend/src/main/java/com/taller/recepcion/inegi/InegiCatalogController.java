package com.taller.recepcion.inegi;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/address")
public class InegiCatalogController {
  private final InegiCatalogFacade facade;
  public InegiCatalogController(InegiCatalogFacade facade) { this.facade = facade; }
  @GetMapping("/streets")
  public List<InegiStreetResponse> streets(@RequestParam String stateCode, @RequestParam String municipalityCode, @RequestParam String q) {
    return facade.search(stateCode, municipalityCode, q);
  }
}
