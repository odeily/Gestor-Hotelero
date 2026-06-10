package app.hotel.gestion.service;

import app.hotel.gestion.dao.EmpleadoDAO;
import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class EmpleadoService {

    private EmpleadoDAO empleadoDAO = new EmpleadoDAO();

    public String procesarRegistroEmpleado(String dni, String nombre, String apellidos, String telefono,
                                           String correo, String direccion, String fechaNacimientoStr,
                                           String tipoEmpleado, String permisos, String salarioStr, String fechaContratacionStr) {
        // Validamos que se hayan introducido los campos mínimos para registrar un Empleado
        if (dni == null || dni.trim().isEmpty()) return "El DNI es obligatorio.";
        if (nombre == null || nombre.trim().isEmpty()) return "El nombre es obligatorio.";
        if (apellidos == null || apellidos.trim().isEmpty()) return "Los apellidos son obligatorios.";
        if (correo == null || !correo.contains("@")) return "El correo electrónico no es válido.";
        if (tipoEmpleado == null || tipoEmpleado.trim().isEmpty()) return "Debe seleccionar un tipo de empleado.";
        if (permisos == null || permisos.trim().isEmpty()) return "Debe seleccionar los permisos.";

        double salario;
        try {
            if (salarioStr != null && !salarioStr.trim().isEmpty()) {
                salario = Double.parseDouble(salarioStr.trim());
            } else {
                return "El salario es obligatorio.";
            }
        } catch (NumberFormatException e) {
            return "El salario debe ser un número válido.";
        }
        // Formateamos el campo de tiempo para que se ajuste al formato obligatorio
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate fechaNac = null;
        // Pasamos la fecha de nacimiento a formato LocalDate
        if (fechaNacimientoStr != null && !fechaNacimientoStr.trim().isEmpty()) {
            try {
                fechaNac = LocalDate.parse(fechaNacimientoStr.trim(), formatter);
            } catch (DateTimeParseException e) {
                return "La fecha de nacimiento debe tener el formato DD-MM-YYYY (ej. 15-04-1995).";
            }
        }
        // Pasamos la fecha de contratacion a formato LocalDate
        LocalDate fechaCont = null;
        if (fechaContratacionStr != null && !fechaContratacionStr.trim().isEmpty()) {
            try {
                fechaCont = LocalDate.parse(fechaContratacionStr.trim(), formatter);
            } catch (DateTimeParseException e) {
                return "La fecha de contratación debe tener el formato DD-MM-YYYY.";
            }
        }
        // Separamos el apellido 1 del apellido 2
        String apellido1 = apellidos.trim();
        String apellido2 = null;
        if (apellidos.trim().contains(" ")) {
            apellido1 = apellidos.trim().substring(0, apellidos.trim().indexOf(" ")).trim();
            apellido2 = apellidos.trim().substring(apellidos.trim().indexOf(" ") + 1).trim();
        }

        final String finalApellido1 = apellido1;
        final String finalApellido2 = apellido2;
        final LocalDate finalFechaNac = fechaNac;
        final LocalDate finalFechaCont = fechaCont;
        final double finalSalario = salario;
        // Ejecutamos la transaccion correspondiente
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> {
                // Verificamos si ya existe el empleado en cuestion
                if (empleadoDAO.existeEmpleado(conn, dni.trim())) {
                    return "Ya existe un empleado registrado con ese DNI.";
                }
                // Registramos al empleado
                boolean exito = empleadoDAO.registrarEmpleado(conn, dni.trim(), nombre.trim(), finalApellido1, finalApellido2,
                        telefono != null ? telefono.trim() : null,
                        correo != null ? correo.trim() : null,
                        direccion != null ? direccion.trim() : null,
                        finalFechaNac, tipoEmpleado.trim(), permisos.trim(), finalSalario, finalFechaCont);
                return exito ? null : "Error al guardar en la base de datos.";
            });
        } catch (Exception e) {
            e.printStackTrace();
            return "Error de base de datos al registrar el empleado: " + e.getMessage();
        }
    }
    // Metodo para obtener el listado completo de empleados en plantilla
    public List<Empleado> obtenerListadoEmpleados() {
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> empleadoDAO.obtenerListadoEmpleados(conn));
        } catch (Exception e) {
            e.printStackTrace();
            return new java.util.ArrayList<>();
        }
    }
    // Metodo para elimianr un empleado concreto
    public void eliminarEmpleado(Empleado empleado) throws Exception {
        // Validaciones previas
        if (empleado == null) {
            throw new Exception("El empleado a eliminar no puede ser nulo.");
        }
        if (empleado.dni() == null || empleado.dni().trim().isEmpty()) {
            throw new Exception("El DNI del empleado a eliminar no puede estar vacío.");
        }
        if (empleado.tipo() == null || empleado.tipo().trim().isEmpty()) {
            throw new Exception("El tipo de empleado es obligatorio.");
        }
        // Se ejecuta la transaccion
        try {
            TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> {
                if (!empleadoDAO.eliminarEmpleado(conn, empleado.dni().trim(), empleado.tipo().trim())) {
                    throw new Exception("No se pudo eliminar el empleado. Es posible que no exista.");
                }
                return null;
            });
        } catch (Exception e) {
            throw new Exception("Error de base de datos al eliminar el empleado: " + e.getMessage());
        }
    }
    // Metodo para obtener un Empleado via dni y tipo
    public Empleado obtenerEmpleado(String dni, String tipo) {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> empleadoDAO.obtenerEmpleado(conn, dni, tipo)
            );
        } catch (Exception e) {
            return null;
        }
    }

    public void modificarEmpleado(Empleado empleado) throws Exception {
        // Verificaciones previas
        if (empleado == null) {
            throw new Exception("El empleado no puede ser nulo.");
        }
        if (empleado.dni() == null || empleado.dni().trim().isEmpty()) {
            throw new Exception("El DNI es obligatorio.");
        }
        if (empleado.nombre() == null || empleado.nombre().trim().isEmpty()) {
            throw new Exception("El nombre es obligatorio.");
        }
        if (empleado.sueldoAnual() <= 0) {
            throw new Exception("El sueldo debe ser un número positivo.");
        }
        
        boolean exito;
        // Se ejecuta la transaccion correspondiente
        try {
            exito = TransactionManager.executeTransaction(
                    Connection.TRANSACTION_SERIALIZABLE,
                    conn -> empleadoDAO.actualizarEmpleado(conn, empleado)
            );
        } catch (Exception e) {
            throw new Exception("Error de base de datos al modificar el empleado: " + e.getMessage());
        }
        if (!exito) {
            throw new Exception("No se pudo actualizar el empleado en la base de datos.");
        }
    }
}
