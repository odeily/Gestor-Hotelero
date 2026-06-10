package app.hotel.gestion.model;
import java.time.LocalDate;

public record Servicio(int idServicio, String nombreServicio, String descripcion, double precio, String categoria, boolean disponibilidad, LocalDate fechaConsumo) {}