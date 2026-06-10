package app.hotel.gestion.service;

import app.hotel.gestion.dao.FichajeDAO;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.time.LocalDateTime;

// Contiene la logica para el fichaje de entrada/salida de empleados
public class FichajeService {

    // Instancia del DAO que accede a fichajes en BD
    private final FichajeDAO fichajeDAO = new FichajeDAO();

    // Registra entrada de empleado (crea fichaje abierto o reutiliza si ya existe)
    public boolean registrarEntradaEnLogin(String rol, String dni) {
        // Valida datos e intenta registrar entrada
        if (!datosValidos(rol, dni)) {
            return false;
        }

        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> {
                if (fichajeDAO.registrarEntrada(conn, rol, dni, LocalDateTime.now())) {
                    return true;
                }
                return fichajeDAO.tieneFichajeAbierto(conn, rol, dni);
            });
        } catch (Exception e) {
            return false;
        }
    }

    // Registra salida de empleado
    public boolean registrarSalida(String rol, String dni) {
        // Valida datos e intenta registrar salida
        if (!datosValidos(rol, dni)) {
            return false;
        }

        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> fichajeDAO.registrarSalida(conn, rol, dni, LocalDateTime.now()));
        } catch (Exception e) {
            return false;
        }
    }

    // Verifica si hay un fichaje abierto
    public boolean tieneFichajeAbierto(String rol, String dni) {
        // Valida datos
        if (!datosValidos(rol, dni)) {
            return false;
        }

        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> fichajeDAO.tieneFichajeAbierto(conn, rol, dni));
        } catch (Exception e) {
            return false;
        }
    }

    // Valida que rol y DNI no sean nulos o vacios
    private boolean datosValidos(String rol, String dni) {
        return rol != null && !rol.isBlank() && dni != null && !dni.isBlank();
    }
}
