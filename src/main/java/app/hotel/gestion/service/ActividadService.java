package app.hotel.gestion.service;

import app.hotel.gestion.dao.ActividadDAO;
import app.hotel.gestion.model.Actividad;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
// Clase dedicada a la lógica y validación de los datos de las actividades previa al DAO
public class ActividadService {

    private ActividadDAO actividadDAO; // DAO

    public ActividadService() {
        this.actividadDAO = new ActividadDAO();
    }

    public boolean registrarActividad(Actividad actividad) {

        if (actividad == null || actividad.titulo() == null || actividad.titulo().isEmpty()) {
            System.err.println("Error: El título de la actividad es obligatorio");
            return false;
        }

        if (actividad.fecha() == null) {
            System.err.println("Error: La fecha de la actividad es obligatoria");
            return false;
        }

        if (actividad.descripcion() == null || actividad.descripcion().isEmpty()) {
            System.err.println("Error: La descripción de la actividad es obligatoria");
            return false;
        }

        // Logica del procesamiento de la transacción, envuelta mediante el TransactionManager para garantizar proteccion
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> {
                if (!actividadDAO.registrarActividad(conn, actividad)) {
                    throw new Exception("Error DAO");
                }
                return true;
            });
        } catch (Exception e) {
            System.err.println("Error de base de datos al registrar actividad: " + e.getMessage());
            return false;
        }
    }

    // Devuelve una lista de actividades con todas las actividades de la base de datos
    public List<Actividad> obtenerTodasLasActividades() {
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED,
                    conn -> actividadDAO.obtenerTodasLasActividades(conn));
        } catch (Exception e) {
            System.err.println("Error de base de datos al obtener actividades: " + e.getMessage());
            return List.of();
        }
    }
    // Devuelve una lista de actividades organizadas para una fecha concreta
    public List<Actividad> consultarActividadesPorFecha(LocalDate fecha) {
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> {
                if (fecha == null) {
                    return actividadDAO.obtenerTodasLasActividades(conn);
                }
                return actividadDAO.obtenerActividadesPorFecha(conn, fecha);
            });
        } catch (Exception e) {
            System.err.println("Error de base de datos al consultar actividades: " + e.getMessage());
            return List.of();
        }
    }

    // Devuelve una lista de actividades organizadas con una fecha y un aforo concretos
    public List<Actividad> consultarActividadesPorFechaYAforoMax(LocalDate fecha, int aforoMax) {
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> {
                if (fecha == null) {
                    return actividadDAO.obtenerTodasLasActividades(conn);
                }
                if (aforoMax <= 0) {
                    return actividadDAO.obtenerActividadesPorFecha(conn, fecha);
                }
                return actividadDAO.obtenerActividadesPorFechaYAforoMax(conn, fecha, aforoMax);
            });
        } catch (Exception e) {
            System.err.println("Error de base de datos al consultar actividades con aforo: " + e.getMessage());
            return List.of();
        }
    }
}
