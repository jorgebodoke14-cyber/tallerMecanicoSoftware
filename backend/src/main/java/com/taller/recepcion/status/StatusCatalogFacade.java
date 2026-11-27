package com.taller.recepcion.status;

import com.taller.recepcion.clients.ClientRepository;
import com.taller.recepcion.users.Role;
import com.taller.recepcion.users.UserAccount;
import com.taller.recepcion.users.UserAccountRepository;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class StatusCatalogFacade {
  private final StatusCatalogRepository statuses; private final UserAccountRepository users; private final ClientRepository clients;
  public StatusCatalogFacade(StatusCatalogRepository statuses, UserAccountRepository users, ClientRepository clients){this.statuses=statuses;this.users=users;this.clients=clients;}
  @Transactional(readOnly=true) public List<StatusDtos.Response> list(String email){requireAdmin(email);return statuses.findAllByOrderByValueAsc().stream().map(StatusDtos.Response::from).toList();}
  @Transactional public StatusDtos.Response create(String email, StatusDtos.Request request){requireAdmin(email);String value=value(request.value());if(statuses.existsByValueIgnoreCase(value))throw new IllegalArgumentException("Ya existe un estatus con este valor");StatusCatalog status=new StatusCatalog();status.setValue(value);status.setDescription(description(request.description()));return StatusDtos.Response.from(statuses.save(status));}
  @Transactional public StatusDtos.Response update(String email, Long id, StatusDtos.Request request){requireAdmin(email);StatusCatalog status=require(id);String value=value(request.value());statuses.findByValueIgnoreCase(value).filter(found->!found.getId().equals(id)).ifPresent(found->{throw new IllegalArgumentException("Ya existe un estatus con este valor");});status.setValue(value);status.setDescription(description(request.description()));return StatusDtos.Response.from(statuses.save(status));}
  @Transactional public void delete(String email, Long id){requireAdmin(email);StatusCatalog status=require(id);if("ACTIVO".equals(status.getValue())||"SUSPENDIDO".equals(status.getValue()))throw new ResponseStatusException(HttpStatus.CONFLICT,"No se puede eliminar un estatus base necesario");if(clients.existsByStatusId(id))throw new ResponseStatusException(HttpStatus.CONFLICT,"No se puede eliminar el estatus porque está siendo utilizado.");statuses.delete(status);}
  @Transactional(readOnly=true) public StatusCatalog required(String value){return statuses.findByValueIgnoreCase(value(value)).orElseThrow(()->new IllegalStateException("No existe el estatus requerido: "+value));}
  private StatusCatalog require(Long id){return statuses.findById(id).orElseThrow(()->new IllegalArgumentException("Estatus no encontrado"));}
  private void requireAdmin(String email){UserAccount user=users.findByEmailIgnoreCase(email).filter(UserAccount::isActive).orElseThrow(()->new org.springframework.security.access.AccessDeniedException("La sesión no está activa"));if(user.getRole()!=Role.ADMINISTRATOR)throw new org.springframework.security.access.AccessDeniedException("Solo Administrador puede administrar estatus");}
  private static String value(String value){if(value==null)throw new IllegalArgumentException("El valor del estatus es obligatorio");String clean=Normalizer.normalize(value.trim(),Normalizer.Form.NFD).replaceAll("\\p{M}","").toUpperCase(Locale.ROOT);if(!clean.matches("[A-Z0-9 _-]{2,48}"))throw new IllegalArgumentException("El valor del estatus no es válido");return clean;}
  private static String description(String value){if(value==null||value.trim().length()<3||value.trim().length()>180)throw new IllegalArgumentException("La descripción debe tener entre 3 y 180 caracteres");return value.trim().replaceAll("\\s+"," ");}
}
