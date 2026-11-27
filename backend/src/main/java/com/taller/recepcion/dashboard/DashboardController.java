package com.taller.recepcion.dashboard;

import java.security.Principal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController @RequestMapping("/api/dashboard")
public class DashboardController {
  private final DashboardFacade facade; public DashboardController(DashboardFacade facade){this.facade=facade;}
  @GetMapping("/summary") public DashboardSummary summary(Principal principal){return facade.summary(principal.getName());}
}
