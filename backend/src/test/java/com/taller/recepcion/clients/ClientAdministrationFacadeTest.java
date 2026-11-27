package com.taller.recepcion.clients;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

import com.taller.recepcion.branches.Branch;
import com.taller.recepcion.branches.BranchRepository;
import com.taller.recepcion.common.DataNormalizer;
import com.taller.recepcion.inegi.InegiCatalogFacade;
import com.taller.recepcion.inegi.InegiStreet;
import com.taller.recepcion.photos.PhotoStorage;
import com.taller.recepcion.photos.PhotoType;
import com.taller.recepcion.photos.PhotoValidator;
import com.taller.recepcion.postal.PostalCatalogFacade;
import com.taller.recepcion.postal.PostalDtos.Address;
import com.taller.recepcion.status.StatusCatalog;
import com.taller.recepcion.status.StatusCatalogFacade;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class ClientAdministrationFacadeTest {
  @Mock private ClientRepository clients;
  @Mock private UserAccountRepository users;
  @Mock private PhotoValidator photos;
  @Mock private PhotoStorage storage;
  @Mock private PostalCatalogFacade postal;
  @Mock private InegiCatalogFacade inegi;
  @Mock private BranchRepository branches;
  @Mock private StatusCatalogFacade statuses;
  @Mock private MultipartFile file;
  @Mock private Branch branchOne;
  @Mock private Branch branchTwo;
  private ClientFacade facade;

  @BeforeEach void setUp() {
    facade = new ClientFacade(clients, users, photos, storage, postal, inegi, branches, new DataNormalizer(), statuses);
    lenient().when(branchOne.getId()).thenReturn(1L); lenient().when(branchOne.getName()).thenReturn("Taller Uno");
    lenient().when(branchTwo.getId()).thenReturn(2L); lenient().when(branchTwo.getName()).thenReturn("Taller Dos");
  }

  @Test void administratorRegistersClientInSelectedWorkshop() {
    actor("admin@test.local", Role.ADMINISTRATOR, null);
    when(branches.findById(2L)).thenReturn(Optional.of(branchTwo));
    validRegistrationMocks();

    facade.register("admin@test.local", request(2L));

    ArgumentCaptor<Client> captured = ArgumentCaptor.forClass(Client.class);
    verify(clients).save(captured.capture());
    assertEquals(branchTwo, captured.getValue().getBranch());
  }

  @Test void administratorCanReadAllWorkshopsWithBoundedAscendingPage() {
    actor("admin@test.local", Role.ADMINISTRATOR, null);
    Client client = client(branchOne, "ACTIVO");
    when(clients.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(client), org.springframework.data.domain.PageRequest.of(1, 10), 21));

    ClientPageResponse page = facade.list("admin@test.local", null, 1, 99, "asc");

    ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
    verify(clients).findAll(pageable.capture());
    assertEquals(10, pageable.getValue().getPageSize());
    assertEquals(1, page.page());
    assertEquals(21, page.totalElements());
    assertEquals(3, page.totalPages());
    assertEquals("ASC", pageable.getValue().getSort().getOrderFor("fullName").getDirection().name());
  }

  @Test void administratorCanReadSelectedWorkshopDescending() {
    actor("admin@test.local", Role.ADMINISTRATOR, null);
    when(branches.findById(2L)).thenReturn(Optional.of(branchTwo));
    when(clients.findAllByBranchId(eq(2L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(client(branchTwo, "ACTIVO"))));

    facade.list("admin@test.local", 2L, 0, 10, "desc");

    ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
    verify(clients).findAllByBranchId(eq(2L), pageable.capture());
    assertEquals("DESC", pageable.getValue().getSort().getOrderFor("fullName").getDirection().name());
  }

  @Test void receptionistCannotReadAnotherWorkshop() {
    actor("secretaria@test.local", Role.RECEPTIONIST, branchOne);

    assertThrows(AccessDeniedException.class, () -> facade.list("secretaria@test.local", 2L, 0, 10, "asc"));
  }

  @Test void receptionistReadsOnlyOwnWorkshop() {
    actor("secretaria@test.local", Role.RECEPTIONIST, branchOne);
    when(clients.findAllByBranchId(eq(1L), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(client(branchOne, "ACTIVO"))));

    facade.list("secretaria@test.local", null, 0, 10, "asc");

    verify(clients).findAllByBranchId(eq(1L), any(Pageable.class));
  }

  @Test void receptionistCannotMoveClientToAnotherWorkshop() {
    actor("secretaria@test.local", Role.RECEPTIONIST, branchOne);
    when(clients.findById(20L)).thenReturn(Optional.of(client(branchOne, "ACTIVO")));

    assertThrows(AccessDeniedException.class, () -> facade.update("secretaria@test.local", 20L, request(2L)));
  }

  @Test void onlyAdministratorSuspendsAndRecordIsSavedAsSuspended() {
    actor("admin@test.local", Role.ADMINISTRATOR, null);
    Client client = client(branchOne, "ACTIVO");
    when(clients.findById(30L)).thenReturn(Optional.of(client)); when(clients.save(client)).thenReturn(client);
    StatusCatalog suspended = new StatusCatalog(); suspended.setValue("SUSPENDIDO"); when(statuses.required("SUSPENDIDO")).thenReturn(suspended);

    facade.suspend("admin@test.local", 30L);

    assertEquals("SUSPENDIDO", client.getStatus().getValue());
    verify(clients).save(client);
  }

  @Test void receptionistCannotSuspendClient() {
    actor("secretaria@test.local", Role.RECEPTIONIST, branchOne);
    assertThrows(AccessDeniedException.class, () -> facade.suspend("secretaria@test.local", 30L));
  }

  @Test void administratorReactivatesSuspendedClient() {
    actor("admin@test.local", Role.ADMINISTRATOR, null);
    Client client = client(branchOne, "SUSPENDIDO");
    StatusCatalog active = new StatusCatalog(); active.setValue("ACTIVO");
    when(clients.findById(31L)).thenReturn(Optional.of(client)); when(clients.save(client)).thenReturn(client); when(statuses.required("ACTIVO")).thenReturn(active);

    facade.reactivate("admin@test.local", 31L);

    assertEquals("ACTIVO", client.getStatus().getValue());
    verify(clients).save(client);
  }

  @Test void cannotReactivateAlreadyActiveClient() {
    actor("admin@test.local", Role.ADMINISTRATOR, null);
    when(clients.findById(32L)).thenReturn(Optional.of(client(branchOne, "ACTIVO")));

    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> facade.reactivate("admin@test.local", 32L));

    assertEquals("El cliente ya se encuentra activo.", error.getMessage());
  }

  @Test void receptionistCannotReactivateClient() {
    actor("secretaria@test.local", Role.RECEPTIONIST, branchOne);

    assertThrows(AccessDeniedException.class, () -> facade.reactivate("secretaria@test.local", 33L));
  }

  @Test void cannotReactivateCancelledOrDeletedClient() {
    actor("admin@test.local", Role.ADMINISTRATOR, null);
    when(clients.findById(34L)).thenReturn(Optional.of(client(branchOne, "CANCELADO")));
    when(clients.findById(35L)).thenReturn(Optional.of(client(branchOne, "ELIMINADO")));

    assertThrows(IllegalArgumentException.class, () -> facade.reactivate("admin@test.local", 34L));
    assertThrows(IllegalArgumentException.class, () -> facade.reactivate("admin@test.local", 35L));
  }

  private void actor(String email, Role role, Branch branch) {
    UserAccount user = new UserAccount(); user.setEmail(email); user.setRole(role); user.setActive(true); user.setBranch(branch);
    when(users.findByEmailIgnoreCase(email)).thenReturn(Optional.of(user));
  }

  private void validRegistrationMocks() {
    when(postal.requireAddress("09", "010", "settlement-1", "01000")).thenReturn(new Address("Ciudad de México", "Álvaro Obregón", "San Ángel", "01000"));
    InegiStreet street = new InegiStreet(); street.setName("Reforma"); street.setStreetType("Avenida"); street.setStreetCode("street-1");
    when(inegi.requireStreet("street-1", "09", "010")).thenReturn(street);
    when(clients.existsByCurp(any())).thenReturn(false); when(clients.existsByRfc(any())).thenReturn(false);
    when(clients.existsByBranchIdAndEmailIgnoreCase(any(), any())).thenReturn(false); when(clients.existsByBranchIdAndPersonalPhone(any(), any())).thenReturn(false);
    when(photos.validate(file)).thenReturn(PhotoType.PNG); when(storage.store(file, PhotoType.PNG)).thenReturn(new PhotoStorage.StoredPhoto("client.png", "image/png"));
    when(clients.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));
  }

  private ClientRegistrationRequest request(Long branchId) {
    return new ClientRegistrationRequest("Ana Prueba Cliente", "Contacto Prueba", 35, LocalDate.of(1990, 1, 1), "5512345678", null,
        "ana@example.test", null, "Reforma", null, "street-1", "INEGI", "12", null, "San Ángel", "Álvaro Obregón", "Ciudad de México", "01000", "09", "010", "settlement-1", file)
        .setIdentity("Ana", "Prueba", "Cliente", "GODE561231HDFRRN09", "GODE561231GR8").setBranchId(branchId);
  }

  private Client client(Branch branch, String status) {
    StatusCatalog catalog = new StatusCatalog(); catalog.setValue(status);
    Client client = new Client(); client.setBranch(branch); client.setFullName("Ana Cliente"); client.setEmail("ana@example.test"); client.setStatus(catalog); return client;
  }
}
