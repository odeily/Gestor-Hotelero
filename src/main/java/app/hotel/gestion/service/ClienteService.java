package app.hotel.gestion.service;

import app.hotel.gestion.dao.ClienteDAO;
import app.hotel.gestion.model.Cliente;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class ClienteService {

    private ClienteDAO clienteDAO = new ClienteDAO();

    public String procesarRegistroCliente(String dni, String nombre, String apellidos, String correo,
                                          String telefono, String direccion, String fechaNacimientoStr,
                                          String pais, String sexoUI) {

        // Validaciones, si acaso alguno de los campos esta vacio se devuelve un mensaje de error
        if (dni == null || dni.trim().isEmpty()) return "El DNI es obligatorio.";
        if (nombre == null || nombre.trim().isEmpty()) return "El nombre es obligatorio.";
        if (apellidos == null || apellidos.trim().isEmpty()) return "Los apellidos son obligatorios.";
        if (correo == null || !correo.contains("@")) return "El correo electrónico no es válido.";
        if (sexoUI == null || sexoUI.isEmpty()) return "Debe seleccionar un sexo.";

        // Transformación de Datos
        String apellido1 = apellidos.trim();
        String apellido2 = null;
        if (apellidos.contains(" ")) {
            apellido1 = apellidos.substring(0, apellidos.indexOf(" ")).trim();
            apellido2 = apellidos.substring(apellidos.indexOf(" ") + 1).trim();
        }
        String sexoBD = sexoUI.equalsIgnoreCase("HOMBRE") ? "M" : "F";

        // Validar el formato de la fecha
        LocalDate fechaNac = null;
        if (fechaNacimientoStr != null && !fechaNacimientoStr.trim().isEmpty()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                fechaNac = LocalDate.parse(fechaNacimientoStr.trim(), formatter);
            } catch (DateTimeParseException e) {
                return "La fecha de nacimiento debe tener el formato DD-MM-YYYY (ej. 15-04-1995).";
            }
        }

        // Empaquetado del nuevo cliente
        Cliente nuevoCliente = new Cliente(dni.trim(), nombre.trim(), apellido1, apellido2,
                telefono.trim(), direccion.trim(), correo.trim(),
                fechaNac, pais.trim(), sexoBD);

        try {
            boolean exito = TransactionManager.executeTransaction(
                    Connection.TRANSACTION_SERIALIZABLE,
                    conn -> clienteDAO.registrarCliente(conn, nuevoCliente)
            );
            return exito ? null : "Error al guardar en la base de datos";
        } catch (Exception e) {
            return "Error al guardar en la base de datos";
        }

    }
    // Metodo para obtener el listado completo de clientes
    public List<Cliente> obtenerListadoClientes() {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> clienteDAO.obtenerListadoClientes(conn)
            );
        } catch (Exception e) {
            return List.of();
        }
    }
    // Metodo para obtener el listado completo de clientes
    public void eliminarCliente(String dni) throws Exception {
        if (dni == null || dni.trim().isEmpty()) {
            throw new Exception("El DNI del cliente a eliminar no puede estar vacío.");
        }

        try {
            TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> {
                if (clienteDAO.eliminarClientePorDNI(conn, dni) == 0) {
                    throw new Exception("No se pudo eliminar el cliente. Es posible que no exista.");
                }
                return null;
            });
        } catch (Exception e) {
            throw new Exception("Error de base de datos al eliminar el cliente: " + e.getMessage());
        }
    }
}
