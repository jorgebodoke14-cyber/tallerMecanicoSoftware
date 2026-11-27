package com.taller.recepcion.inegi;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "inegi_localities")
public class InegiLocality {
  @EmbeddedId private InegiLocalityId id;
  private String name;
  private String scope;
  public InegiLocalityId getId() { return id; } public void setId(InegiLocalityId id) { this.id = id; }
  public String getName() { return name; } public void setName(String name) { this.name = name; }
  public String getScope() { return scope; } public void setScope(String scope) { this.scope = scope; }
}
