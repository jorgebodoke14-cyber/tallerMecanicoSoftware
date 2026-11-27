package com.taller.recepcion.dashboard;

import com.taller.recepcion.branches.BranchRepository;
import com.taller.recepcion.clients.ClientRepository;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardFacade {
  private final ClientRepository clients; private final BranchRepository branches; private final UserAccountRepository users;
  public DashboardFacade(ClientRepository clients, BranchRepository branches, UserAccountRepository users) { this.clients=clients; this.branches=branches; this.users=users; }
  @Transactional(readOnly=true) public DashboardSummary summary(String email) {
    UserAccount actor=users.findByEmailIgnoreCase(email).filter(UserAccount::isActive).orElseThrow(()->new AccessDeniedException("La sesion no esta activa"));
    if(actor.getRole()==Role.ADMINISTRATOR) return new DashboardSummary(clients.count(),clients.countByStatusValueIgnoreCase("ACTIVO"),clients.countByStatusValueIgnoreCase("SUSPENDIDO"),branches.count(),null);
    if(actor.getRole()!=Role.RECEPTIONIST || actor.getBranch()==null) throw new AccessDeniedException("No tienes acceso al dashboard administrativo");
    Long branchId=actor.getBranch().getId(); return new DashboardSummary(clients.countByBranchId(branchId),clients.countByBranchIdAndStatusValueIgnoreCase(branchId,"ACTIVO"),clients.countByBranchIdAndStatusValueIgnoreCase(branchId,"SUSPENDIDO"),null,actor.getBranch().getName());
  }
}
