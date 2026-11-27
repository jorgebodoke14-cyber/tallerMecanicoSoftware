package com.taller.recepcion.branches;

import com.taller.recepcion.common.DataNormalizer;
import com.taller.recepcion.address.AddressValidationService;
import com.taller.recepcion.address.ValidatedAddress;
import com.taller.recepcion.photos.PhotoStorage;
import com.taller.recepcion.photos.PhotoType;
import com.taller.recepcion.photos.PhotoValidator;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class WorkshopFacade {
  private static final Pattern RFC = Pattern.compile("^(?:[A-Z&Ñ]{3}|[A-Z&Ñ]{4})\\d{6}[A-Z0-9]{3}$");
  private final BranchRepository branches; private final UserAccountRepository users; private final PhotoValidator photos;
  private final PhotoStorage storage; private final DataNormalizer normalizer; private final AddressValidationService addresses;
  public WorkshopFacade(BranchRepository branches, UserAccountRepository users, PhotoValidator photos, PhotoStorage storage, DataNormalizer normalizer, AddressValidationService addresses) {
    this.branches=branches; this.users=users; this.photos=photos; this.storage=storage; this.normalizer=normalizer; this.addresses=addresses;
  }
  @Transactional(readOnly = true)
  public List<WorkshopResponse> list(String email) {
    UserAccount actor = actor(email);
    if (actor.getRole() == Role.ADMINISTRATOR) return branches.findAll().stream().map(WorkshopResponse::from).toList();
    return List.of(WorkshopResponse.from(actor.getBranch()));
  }
  @Transactional
  public WorkshopResponse create(String email, WorkshopRegistrationRequest request, MultipartFile photo) {
    requireAdmin(actor(email));
    required(request.name(), "Nombre del taller"); required(request.legalName(), "Razon social");
    String cleanPhone = normalizer.phone(request.phone()); if (!cleanPhone.matches("\\d{10}")) throw new IllegalArgumentException("El telefono debe tener 10 digitos");
    String normalizedRfc = normalizer.upper(request.rfc()); if (normalizedRfc == null || !RFC.matcher(normalizedRfc).matches()) throw new IllegalArgumentException("El RFC del taller no tiene un formato valido");
    if (branches.existsByRfc(normalizedRfc)) throw new IllegalArgumentException("Ya existe un taller con ese RFC");
    String normalizedEmail = normalizer.email(request.email()); if (normalizedEmail == null || !normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) throw new IllegalArgumentException("El email del taller no tiene un formato valido");
    ValidatedAddress address = addresses.validate(request.address());
    PhotoType photoType = photos.validate(photo); PhotoStorage.StoredPhoto stored = storage.store(photo, photoType);
    Branch branch = new Branch(); branch.setCode("WORK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT));
    branch.setName(normalizer.text(request.name())); branch.setLegalName(normalizer.text(request.legalName()));
    branch.setPhone(cleanPhone); branch.setRfc(normalizedRfc); branch.setEmail(normalizedEmail); branch.setPhotoKey(stored.storageKey()); branch.setPhotoMimeType(stored.mimeType());
    applyAddress(branch, request, address);
    return WorkshopResponse.from(branches.save(branch));
  }
  private void applyAddress(Branch branch, WorkshopRegistrationRequest request, ValidatedAddress resolved) {
    var postal = resolved.postal(); var street = resolved.street(); var input = request.address();
    branch.setState(postal.state()); branch.setMunicipality(postal.municipality()); branch.setNeighborhood(postal.settlement()); branch.setPostalCode(postal.postalCode());
    branch.setStateCode(input.stateCode()); branch.setMunicipalityCode(input.municipalityCode()); branch.setSettlementId(input.settlementId());
    branch.setStreet(street == null ? compact(input.street()) : street.getName()); branch.setStreetType(street == null ? normalizer.text(input.streetType()) : street.getStreetType());
    branch.setStreetCode(street == null ? null : street.getStreetCode()); branch.setStreetSource(input.streetSource().trim().toUpperCase(Locale.ROOT));
    branch.setExteriorNumber(normalizer.text(input.exteriorNumber())); branch.setInteriorNumber(input.interiorNumber() == null || input.interiorNumber().isBlank() ? null : normalizer.text(input.interiorNumber()));
    String interior = branch.getInteriorNumber() == null ? "" : " Int. " + branch.getInteriorNumber();
    branch.setFullAddress(branch.getStreet() + " " + branch.getExteriorNumber() + interior + ", " + branch.getNeighborhood() + ", " + branch.getMunicipality() + ", " + branch.getState() + ", CP " + branch.getPostalCode());
  }
  private UserAccount actor(String email) { return users.findByEmailIgnoreCase(email).filter(UserAccount::isActive).orElseThrow(() -> new AccessDeniedException("La sesion no esta activa")); }
  private void requireAdmin(UserAccount actor) { if (actor.getRole() != Role.ADMINISTRATOR) throw new AccessDeniedException("Solo Administrador puede registrar talleres"); }
  private static String compact(String value) { return value.trim().replaceAll("\\s+", " "); }
  private static void required(String value, String field) { if (value == null || value.trim().length() < 2 || value.trim().length() > 180) throw new IllegalArgumentException(field + " es obligatorio"); }
}
