package app.hotel.gestion.model;
import java.time.LocalDate;
// Un Record nos permite crear clases cuya unica mision va a ser transportar datos
// Java genera automáticamente los getters, el constructor, equals, hashCode y toString
public record Reserva(int idReserva, String dniTitular, int idHabitacion, LocalDate fechaInicio, LocalDate fechaFin, String metodoPago) {}