package com.taller.recepcion.dashboard;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.taller.recepcion.branches.Branch;
import com.taller.recepcion.branches.BranchRepository;
import com.taller.recepcion.clients.ClientRepository;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DashboardFacadeTest {
  @Test void administratorReceivesGlobalCounts() {
    ClientRepository clients=mock(ClientRepository.class); BranchRepository branches=mock(BranchRepository.class); UserAccountRepository users=mock(UserAccountRepository.class); UserAccount admin=user(Role.ADMINISTRATOR,null); when(users.findByEmailIgnoreCase("admin@test")).thenReturn(Optional.of(admin)); when(clients.count()).thenReturn(12L); when(clients.countByStatusValueIgnoreCase("ACTIVO")).thenReturn(10L); when(clients.countByStatusValueIgnoreCase("SUSPENDIDO")).thenReturn(2L); when(branches.count()).thenReturn(3L);
    DashboardSummary result=new DashboardFacade(clients,branches,users).summary("admin@test"); assertEquals(12,result.totalClients()); assertEquals(3,result.totalWorkshops());
  }
  @Test void secretaryReceivesOnlyOwnBranchCounts() {
    ClientRepository clients=mock(ClientRepository.class); BranchRepository branches=mock(BranchRepository.class); UserAccountRepository users=mock(UserAccountRepository.class); Branch branch=mock(Branch.class); when(branch.getId()).thenReturn(7L); when(branch.getName()).thenReturn("Taller siete"); UserAccount secretary=user(Role.RECEPTIONIST,branch); when(users.findByEmailIgnoreCase("secretary@test")).thenReturn(Optional.of(secretary)); when(clients.countByBranchId(7L)).thenReturn(4L); when(clients.countByBranchIdAndStatusValueIgnoreCase(7L,"ACTIVO")).thenReturn(3L); when(clients.countByBranchIdAndStatusValueIgnoreCase(7L,"SUSPENDIDO")).thenReturn(1L);
    DashboardSummary result=new DashboardFacade(clients,branches,users).summary("secretary@test"); assertEquals(4,result.totalClients()); assertNull(result.totalWorkshops()); assertEquals("Taller siete",result.workshopName()); verify(clients,never()).count();
  }
  private static UserAccount user(Role role, Branch branch) { UserAccount user=new UserAccount(); user.setEmail("user@test"); user.setRole(role); user.setBranch(branch); user.setActive(true); return user; }
}
