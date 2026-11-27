package com.taller.recepcion.clients;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.taller.recepcion.branches.Branch;
import com.taller.recepcion.inegi.InegiCatalogFacade;
import com.taller.recepcion.photos.PhotoStorage;
import com.taller.recepcion.photos.PhotoType;
import com.taller.recepcion.photos.PhotoValidator;
import com.taller.recepcion.postal.PostalCatalogFacade;
import com.taller.recepcion.postal.PostalDtos.Address;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

@ExtendWith(MockitoExtension.class)
class ClientFacadeTest {
  @Mock private ClientRepository clients;
  @Mock private UserAccountRepository users;
  @Mock private PhotoValidator photoValidator;
  @Mock private PhotoStorage photoStorage;
  @Mock private PostalCatalogFacade postalCatalog;
  @Mock private InegiCatalogFacade inegiCatalog;
  @Mock private MultipartFile photo;
  @Mock private Branch branch;
  private ClientFacade facade;

  @BeforeEach void setUp() {
    facade = new ClientFacade(clients, users, photoValidator, photoStorage, postalCatalog, inegiCatalog);
    UserAccount actor = new UserAccount(); actor.setEmail("recepcion@taller.test"); actor.setActive(true); actor.setRole(Role.RECEPTIONIST); actor.setBranch(branch);
    lenient().when(branch.getId()).thenReturn(7L);
    lenient().when(users.findByEmailIgnoreCase(actor.getEmail())).thenReturn(Optional.of(actor));
  }

  @Test void persistsManualStreetWithNullStreetCodeAndOptionalInterior() {
    when(postalCatalog.requireAddress("13", "070", "settlement-1", "42890")).thenReturn(new Address("Hidalgo", "Tepeji del Rio de Ocampo", "San Mateo Buenavista", "42890"));
    when(clients.existsByBranchIdAndEmailIgnoreCase(7L, "cliente@taller.test")).thenReturn(false);
    when(clients.existsByBranchIdAndPersonalPhone(7L, "7711234567")).thenReturn(false);
    when(photoValidator.validate(photo)).thenReturn(PhotoType.PNG);
    when(photoStorage.store(eq(photo), eq(PhotoType.PNG))).thenReturn(new PhotoStorage.StoredPhoto("test-photo.png", "image/png"));
    when(clients.save(any(Client.class))).thenAnswer(invocation -> invocation.getArgument(0));

    facade.register("recepcion@taller.test", request("MANUAL", null, "Calle privada", "25", null));

    ArgumentCaptor<Client> captured = ArgumentCaptor.forClass(Client.class);
    verify(clients).save(captured.capture());
    assertEquals("MANUAL", captured.getValue().getStreetSource());
    assertNull(captured.getValue().getStreetCode());
    assertEquals("Calle privada", captured.getValue().getStreet());
    assertEquals("25", captured.getValue().getExteriorNumber());
    assertNull(captured.getValue().getInteriorNumber());
    verify(inegiCatalog, never()).requireStreet(any(), any(), any());
  }

  @Test void rejectsMissingExteriorNumberBeforeCatalogAccess() {
    assertThrows(IllegalArgumentException.class, () -> facade.register("recepcion@taller.test", request("MANUAL", null, "Calle privada", "", null)));
    verify(postalCatalog, never()).requireAddress(any(), any(), any(), any());
  }

  @Test void rejectsInegiStreetWithoutSelectedCode() {
    assertThrows(IllegalArgumentException.class, () -> facade.register("recepcion@taller.test", request("INEGI", null, "Avenida Reforma", "25", "B")));
    verify(inegiCatalog, never()).requireStreet(any(), any(), any());
  }

  private ClientRegistrationRequest request(String source, String streetCode, String street, String exterior, String interior) {
    return new ClientRegistrationRequest("Cliente Temporal", "Contacto Temporal", 30, LocalDate.now().minusYears(30), "7711234567", null,
        "cliente@taller.test", null, street, null, streetCode, source, exterior, interior,
        "San Mateo Buenavista", "Tepeji del Rio de Ocampo", "Hidalgo", "42890", "13", "070", "settlement-1", photo);
  }
}
