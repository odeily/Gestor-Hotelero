package app.hotel.gestion.model;

import java.time.LocalDate;

// Representa una incidencia reportada por un cliente
public record Incidencia(int numero, String cliente, String nombreCliente, LocalDate fecha, String descripcion, int idReserva, int habitacion, LocalDate fechaInicioReserva, LocalDate fechaFinReserva) {}
