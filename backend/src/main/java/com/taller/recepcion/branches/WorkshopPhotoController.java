package com.taller.recepcion.branches;

import com.taller.recepcion.photos.PhotoStorage;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import java.security.Principal;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class WorkshopPhotoController {
  private final BranchRepository branches; private final UserAccountRepository users; private final PhotoStorage storage;
  public WorkshopPhotoController(BranchRepository branches, UserAccountRepository users, PhotoStorage storage) { this.branches=branches; this.users=users; this.storage=storage; }
  @GetMapping("/api/workshops/photos/{storageKey:.+}") public ResponseEntity<byte[]> load(@PathVariable String storageKey, Principal principal) {
    UserAccount actor=users.findByEmailIgnoreCase(principal.getName()).orElseThrow(); Branch workshop=branches.findAll().stream().filter(item -> storageKey.equals(item.getPhotoKey())).findFirst().orElseThrow(() -> new IllegalArgumentException("Fotografia no encontrada"));
    if(actor.getRole()!=Role.ADMINISTRATOR && (actor.getBranch()==null || !actor.getBranch().getId().equals(workshop.getId()))) throw new AccessDeniedException("No puedes consultar la fotografia de otro taller");
    return ResponseEntity.ok().contentType(MediaType.parseMediaType(workshop.getPhotoMimeType())).body(storage.load(storageKey));
  }
}
