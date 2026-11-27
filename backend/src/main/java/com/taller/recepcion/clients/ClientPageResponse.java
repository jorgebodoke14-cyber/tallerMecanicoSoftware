package com.taller.recepcion.clients;

import java.util.List;
import org.springframework.data.domain.Page;

public record ClientPageResponse(List<ClientSummaryResponse> content, int page, int size, long totalElements,
    int totalPages, boolean first, boolean last) {
  static ClientPageResponse from(Page<Client> clients) {
    return new ClientPageResponse(clients.getContent().stream().map(ClientSummaryResponse::from).toList(), clients.getNumber(),
        clients.getSize(), clients.getTotalElements(), clients.getTotalPages(), clients.isFirst(), clients.isLast());
  }
}
