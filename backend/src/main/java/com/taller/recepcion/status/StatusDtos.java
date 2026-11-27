package com.taller.recepcion.status;

public final class StatusDtos {
  private StatusDtos() {}
  public record Request(String value, String description) {}
  public record Response(Long id, String value, String description) {
    static Response from(StatusCatalog status){ return new Response(status.getId(), status.getValue(), status.getDescription()); }
  }
}
