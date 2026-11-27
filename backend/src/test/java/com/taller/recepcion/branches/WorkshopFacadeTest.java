package com.taller.recepcion.branches;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.taller.recepcion.address.AddressValidationService;
import com.taller.recepcion.address.StructuredAddress;
import com.taller.recepcion.common.DataNormalizer;
import com.taller.recepcion.inegi.InegiCatalogFacade;
import com.taller.recepcion.inegi.InegiStreet;
import com.taller.recepcion.photos.PhotoStorage;
import com.taller.recepcion.photos.PhotoType;
import com.taller.recepcion.photos.PhotoValidator;
import com.taller.recepcion.postal.PostalCatalogFacade;
import com.taller.recepcion.postal.PostalDtos.Address;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class WorkshopFacadeTest {
  @Mock private BranchRepository branches;
  @Mock private UserAccountRepository users;
  @Mock private PhotoValidator photos;
  @Mock private PhotoStorage storage;
  @Mock private PostalCatalogFacade postal;
  @Mock private InegiCatalogFacade inegi;
  @Mock private MultipartFile photo;
  private WorkshopFacade facade;

  @BeforeEach void setUp() { facade = new WorkshopFacade(branches, users, photos, storage, new DataNormalizer(), new AddressValidationService(postal, inegi)); }

  @Test void administratorRegistersWorkshop() {
    actor("admin@test.local", Role.ADMINISTRATOR, null); when(branches.existsByRfc("TAL010101AA1")).thenReturn(false);
    when(photos.validate(photo)).thenReturn(PhotoType.PNG); when(storage.store(photo, PhotoType.PNG)).thenReturn(new PhotoStorage.StoredPhoto("workshop.png", "image/png"));
    when(branches.save(any(Branch.class))).thenAnswer(invocation -> invocation.getArgument(0));
    validAddress();

    facade.create("admin@test.local", request(), photo);

    ArgumentCaptor<Branch> captured = ArgumentCaptor.forClass(Branch.class); verify(branches).save(captured.capture());
    assertEquals("taller centro", captured.getValue().getName()); assertEquals("TAL010101AA1", captured.getValue().getRfc()); assertEquals("01000", captured.getValue().getPostalCode()); assertEquals("Reforma", captured.getValue().getStreet());
  }

  @Test void administratorListsAllWorkshops() {
    actor("admin@test.local", Role.ADMINISTRATOR, null); Branch one = branch("Uno"); Branch two = branch("Dos"); when(branches.findAll()).thenReturn(List.of(one, two));
    assertEquals(2, facade.list("admin@test.local").size());
  }

  @Test void receptionistCannotRegisterWorkshop() {
    actor("secretaria@test.local", Role.RECEPTIONIST, branch("Uno"));
    assertThrows(AccessDeniedException.class, () -> facade.create("secretaria@test.local", request(), photo));
  }

  @Test void receptionistListsOnlyAssignedWorkshop() {
    Branch own = branch("Uno"); actor("secretaria@test.local", Role.RECEPTIONIST, own);
    assertEquals(1, facade.list("secretaria@test.local").size());
  }

  private void actor(String email, Role role, Branch branch) { UserAccount user = new UserAccount(); user.setEmail(email); user.setActive(true); user.setRole(role); user.setBranch(branch); when(users.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user)); }
  private Branch branch(String name) { Branch branch = new Branch(); branch.setName(name); branch.setCode("WORK-" + name); return branch; }
  private WorkshopRegistrationRequest request() { return new WorkshopRegistrationRequest("Taller Centro", "Taller Centro SA", "5512345678", "TAL010101AA1", "contacto@example.test", new StructuredAddress("Reforma", "Avenida", "street-1", "INEGI", "1", null, "01000", "09", "010", "settlement-1")); }
  private void validAddress() { when(postal.requireAddress("09", "010", "settlement-1", "01000")).thenReturn(new Address("Ciudad de México", "Álvaro Obregón", "San Ángel", "01000")); InegiStreet street = new InegiStreet(); street.setName("Reforma"); street.setStreetType("Avenida"); street.setStreetCode("street-1"); when(inegi.requireStreet("street-1", "09", "010")).thenReturn(street); }
}
