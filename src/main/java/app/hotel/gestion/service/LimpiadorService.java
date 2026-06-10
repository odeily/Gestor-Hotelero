package app.hotel.gestion.service;

import app.hotel.gestion.dao.LimpiadorDAO;
import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.util.List;

// Servicio para gestionar todas las operaciones relacionadas con los limpiadores
public class LimpiadorService {

    private LimpiadorDAO limpiadorDAO = new LimpiadorDAO(); // Instancia del DAO de los Limpiadores para interactuar con la base de datos

    // Metodo para ejecutar la transaccion de Obtener la Carga de Trabajo de los Limpiadores
    // El controlador le pasa el intervalo de tiempo seleccionado por el usuario, y el servicio se encarga de gestionar la transaccion
    public List<LimpiadorDAO.CargaTrabajoLimpiador> obtenerCargaTrabajoLimpiadores(String intervalo) {
        // Ejecutar la transaccion con READ_COMMITTED porque es una consulta de solo lectura que no necesita bloquear por completo la tabla de limpiezas
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> {
                return limpiadorDAO.obtenerCargaTrabajoLimpiadores(conn, intervalo);
            });
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }

    // Metodo para obtener el listado de Limpiadores registrados en el sistema, utilizado para mostrarlo en la ventana de gestion de limpiadores
    public List<Empleado> obtenerListadoLimpiadores() {
        // Ejecutar la transaccion con READ_COMMITTED ya que solamente se va a leer la tabla de limpiadores
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED,
                    conn -> limpiadorDAO.obtenerListadoLimpiadores(conn));
        } catch (Exception e) {
            return List.of();
        }
    }

    // Metodo para eliminar un limpiador del sistema, utilizado en la ventana de gestion de limpiadores
    public boolean eliminarLimpiador(String dni) {
        // Ejecutar la transaccion con SERIALIZABLE porque se van a eliminar registros de la tabla de limpiadores,
        // y es importante evitar cualquier tipo de inconsistencia o conflicto con otras transacciones que puedan estar accediendo a esa tabla al mismo tiempo
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE,
                    conn -> limpiadorDAO.eliminarLimpiador(conn, dni));
        } catch (Exception e) {
            return false;
        }
    }

    // Metodo que gestiona el registro de una limpieza realizada por un limpiador, ya sea de habitaciones o instalaciones
    public boolean registrarLimpieza(String tipoLimpieza, String dniLimpiador, List<Integer> idsZonas) {
        // Comprobar la validez de los datos de entrada antes de intentar registrar la limpieza
        if (dniLimpiador == null || dniLimpiador.isBlank() || idsZonas == null || idsZonas.isEmpty()) {
            return false;
        }
        // Comprobar que el tipo de limpieza es valido
        if (tipoLimpieza == null || tipoLimpieza.isBlank()) {
            return false;
        }

        // Controlador siempre manda "HABITACION" o "INSTALACION", pero se normaliza el string por seguridad
        String tipoNormalizado = tipoLimpieza.trim().toUpperCase();
        if (!"HABITACION".equals(tipoNormalizado) && !"INSTALACION".equals(tipoNormalizado)) {
            return false;
        }

        // Ejecutar la transaccion para registrar la limpieza llamando al DAO
        // Se utiliza READ_COMMITTED para no bloquear por completo la tabla de limpiezas
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn ->
                    limpiadorDAO.registrarLimpieza(conn, tipoNormalizado, dniLimpiador, idsZonas)
            );
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // Transaccion auxiliar para obtener las habitaciones que ya han sido limpiadas hoy
    // Utilizada para poder deshabilitar (poner en gris) aquellas habitaciones que hayan sido limpiadas, evitando registros duplicados
    public List<Integer> obtenerHabitacionesLimpiadasHoy() {
        // READ_COMMITED porque es una consulta de solo lectura
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> {
                return limpiadorDAO.obtenerHabitacionesLimpiadasHoy(conn);
            });
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }


    // Exactamente lo mismo que la anterior, pero para Instalaciones
    // Ambas comunican la informacion al controlador para actualizar el estado visual de la ventana
    public List<Integer> obtenerInstalacionesLimpiadasHoy() {
        // READ_COMMITED porque es una consulta de solo lectura
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> {
                return limpiadorDAO.obtenerInstalacionesLimpiadasHoy(conn);
            });
        } catch (Exception e) {
            e.printStackTrace();
            return List.of();
        }
    }
}
