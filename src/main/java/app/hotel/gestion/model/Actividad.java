package app.hotel.gestion.model;
import java.time.LocalDateTime;

public record Actividad(String titulo, int idInstalacion, String nombreInstalacion, int aforoMax, String dniAnimador, LocalDateTime fecha, String descripcion) {}
