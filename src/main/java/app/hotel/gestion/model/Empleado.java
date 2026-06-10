package app.hotel.gestion.model;

import java.time.LocalDate;

public record Empleado(String dni, String nombre, String apellido1, String apellido2, String telefono, String direccion, String correoElectronico, LocalDate fechaNacimiento, String permisosBD, LocalDate fechaContratacion, double sueldoAnual, String clave, String tipo) {}
