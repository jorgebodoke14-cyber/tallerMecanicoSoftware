package com.taller.recepcion.dashboard;

public record DashboardSummary(long totalClients, long activeClients, long suspendedClients, Long totalWorkshops, String workshopName) {}
