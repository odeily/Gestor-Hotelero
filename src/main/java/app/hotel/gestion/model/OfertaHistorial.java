package app.hotel.gestion.model;

// Representa el registro de una oferta enviada a un cliente con fecha y estado
public record OfertaHistorial(int idOferta, String fechaHora, String estado, String descripcion) {}
