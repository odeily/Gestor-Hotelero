package app.hotel.gestion.model;
import java.time.LocalDate;
public record Cliente(String dni, String nombre, String apellido1, String apellido2, String telefono, String direccion, String correoElectronico, LocalDate fechaNacimiento, String paisOrigen, String sexo) {}