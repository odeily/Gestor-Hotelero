package app.hotel.gestion.service;

import app.hotel.gestion.dao.HabitacionDAO;
import app.hotel.gestion.model.Habitacion;
import app.hotel.gestion.util.TransactionManager;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

// Clase de servicio para gestionar la lógica de las habitaciones del hotel
public class HabitacionService {

    // Instancia del DAO para interactuar con la base de datos
    private HabitacionDAO habitacionDAO = new HabitacionDAO();

    // Recupera todas las habitaciones registradas en el sistema
    public List<Habitacion> obtenerListadoHabitaciones() {
        try {
            // Usamos READ_COMMITTED: nivel de aislamiento equilibrado para consultas de lectura general
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> habitacionDAO.obtenerListadoHabitacionesTransaccion(conn)
            );
        } catch (Exception e) {
            // Si la base de datos falla, logueamos el error y devolvemos lista vacía para no romper la integridad
            System.err.println("Error en transacción al listar habitaciones: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Busca habitaciones que no tengan reservas en un rango de fechas
    public List<Habitacion> obtenerHabitacionesDisponibles(java.time.LocalDate inicio, java.time.LocalDate fin, int capacidadMin){
        try {
            // Mantenemos READ_COMMITTED para permitir fluidez en las consultas de los clientes
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> habitacionDAO.obtenerHabitacionesDisponiblesTransaccion(conn, inicio, fin, capacidadMin)
            );
        } catch (Exception e) {
            System.err.println("Error en transacción al buscar habitaciones libres: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}