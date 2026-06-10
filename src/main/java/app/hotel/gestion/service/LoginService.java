package app.hotel.gestion.service;

import app.hotel.gestion.dao.LoginDAO;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
// Clase dedicada a la validación y lógica del login previo al DAO
public class LoginService {

    private LoginDAO loginDAO = new LoginDAO(); // DAO

    // Método que ejecuta el controlador para extraer los campos DNI y contraseña de la vista y arrancar la sesion
    public String[] procesarLogin(String dni, String pass) {

        // Validar que los campos no estén vacíos
        if (dni == null || dni.trim().isEmpty() || pass == null || pass.trim().isEmpty()) {
            return new String[]{"ERROR", "Rellena todos los campos."};
        }

        // Consultar a la base de datos a través del DAO y la encapsulacion del TransactionManager
        String[] datosSesion;
        try {
            datosSesion = TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> loginDAO.validarLoginMultiusuario(conn, dni, pass)
            );
        } catch (Exception e) {
            return new String[]{"ERROR", "Error de base de datos."};
        }

        // Evaluar la respuesta de la base de datos
        if (datosSesion == null) {
            return new String[]{"ERROR", "DNI o contraseña incorrectos."};
        }

        return datosSesion;
    }

    // Metodo que valida si una contraseña es valida y la sustituye por otra introducida
    public boolean cambiarContrasena(String dni, String rol, String claveActual, String claveNueva) {
        // Validacion previa (campos obligatorios)
        if (dni == null || dni.trim().isEmpty()
                || rol == null || rol.trim().isEmpty()
                || claveActual == null || claveActual.trim().isEmpty()
                || claveNueva == null || claveNueva.trim().isEmpty()) {
            return false;
        }
        // Ejecucion de la transaccion
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> {
                String[] datosSesion = loginDAO.validarLoginMultiusuario(conn, dni, claveActual);// Metodo DAO encapsulado
                if (datosSesion == null) { //Si no se validan los datos
                    return false;
                }
                // Si la clave es correcta se procede al login
                return loginDAO.cambiarClave(conn, dni, rol, claveNueva);
            });
        } catch (Exception e) {
            return false;
        }
    }
}
