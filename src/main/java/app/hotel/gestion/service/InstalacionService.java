package app.hotel.gestion.service;

import app.hotel.gestion.dao.InstalacionDAO;
import app.hotel.gestion.model.Instalacion;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.util.List;

// Esta capa es el "cerebro". Aquí validamos reglas de negocio antes de tocar la base de datos.
public class InstalacionService {

    private final InstalacionDAO instalacionDAO;

    public InstalacionService() {
        // El service conoce al DAO, pero el DAO no sabe nada del service.
        this.instalacionDAO = new InstalacionDAO();
    }

    // Recupera el listado completo de instalaciones.
    public List<Instalacion> obtenerTodasLasInstalaciones() {
        try {
            // Usamos READ_COMMITTED porque para una lista no necesitamos bloquear la tabla entera.
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> instalacionDAO.obtenerTodasLasInstalaciones(conn)
            );
        } catch (Exception e) {
            // Si algo falla, devolvemos una lista vacía para que la interfaz no explote.
            return List.of();
        }
    }

    // Busca una instalación específica por su nombre exacto
    public Instalacion buscarInstalacionPorNombre(String nombre) {
        //Si no se le pasa nombre, no abre la base de datos.
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> instalacionDAO.obtenerInstalacionPorNombre(conn, nombre)
            );
        } catch (Exception e) {
            return null;
        }
    }

    // Aplica cambios a una instalación existente
    public void modificarInstalacion(Instalacion instalacion) throws Exception {

        if (instalacion.nombre() == null || instalacion.nombre().trim().isEmpty()) {
            throw new Exception("El nombre de la instalación no puede estar vacío.");
        }
        if (instalacion.aforoMax() <= 0) {
            throw new Exception("El aforo debe ser un número positivo.");
        }

        int filasAfectadas;
        try {
            // Aquí usamos SERIALIZABLE. Evita que alguien modifique la misma fila mientras nosotros estamos en ello.
            filasAfectadas = TransactionManager.executeTransaction(
                    Connection.TRANSACTION_SERIALIZABLE,
                    conn -> instalacionDAO.actualizarInstalacion(conn, instalacion)
            );
        } catch (Exception e) {
            throw new Exception("Error al actualizar la instalación: " + e.getMessage());
        }

        // Si el DAO devuelve 0, es que el ID que tenemos ya no está en la base de datos.
        if (filasAfectadas == 0) {
            throw new Exception("No se pudo actualizar la instalación. Es posible que ya no exista.");
        }
    }

    // Borra una instalación del sistema por su ID
    public void eliminarInstalacion(int idInstalacion) throws Exception {
        int filasAfectadas;
        try {
            filasAfectadas = TransactionManager.executeTransaction(
                    Connection.TRANSACTION_SERIALIZABLE,
                    conn -> instalacionDAO.eliminarInstalacion(conn, idInstalacion)
            );
        } catch (Exception e) {
            // Si hay una clave foránea, saltará aquí.
            throw new Exception("Error al eliminar la instalación: " + e.getMessage());
        }

        if (filasAfectadas == 0) {
            throw new Exception("No se pudo eliminar la instalación. Es posible que ya no exista.");
        }
    }
}