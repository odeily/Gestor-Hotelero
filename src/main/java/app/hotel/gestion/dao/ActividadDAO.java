package app.hotel.gestion.dao;

import app.hotel.gestion.model.Actividad;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ActividadDAO extends BaseDAO<Actividad> {

    @Override
    protected Actividad mapRow(ResultSet rs) throws SQLException {
        return new Actividad(
                rs.getString("titulo"),
                rs.getInt("instalacion"),
                rs.getString("nombre_instalacion"),
                rs.getInt("aforo_max"),
                rs.getString("animador"),
                rs.getTimestamp("fecha").toLocalDateTime(),
                rs.getString("descripcion")
        );
    }

    // Metodo para regsitrar una nueva actividad en el calendario del hotel
    // Para que sea atómica se ejecuta dentro de una transaccion
    public boolean registrarActividad(Connection conn, Actividad actividad) throws SQLException {
        String sql = "INSERT INTO ORGANIZAR_ACTIVIDAD (titulo, instalacion, animador, fecha, descripcion) " +
                "VALUES (?, ?, ?, ?, ?)";
        return executeUpdate(conn, sql, actividad.titulo(), actividad.idInstalacion(),
                actividad.dniAnimador(), actividad.fecha(), actividad.descripcion());
    }

    // Metodo que recupera las actividades organizadas para una fecha concreta
    public List<Actividad> obtenerActividadesPorFecha(Connection conn, LocalDate fecha) throws SQLException {
        // Se emplea la función DATE para comparar las fechas
        String sql = "SELECT oa.titulo, oa.instalacion, i.nombre as nombre_instalacion, i.aforo_max, oa.animador, oa.fecha, oa.descripcion " +
                     "FROM ORGANIZAR_ACTIVIDAD oa " +
                     "JOIN INSTALACION i ON oa.instalacion = i.id_instalacion " +
                     "WHERE DATE(oa.fecha) = ?";
        return executeQuery(conn, sql, fecha);
    }

    // Metodo que recupera el historico y las futuras actividades organizadas
    public List<Actividad> obtenerTodasLasActividades(Connection conn) throws SQLException {
        // Se ordenan por fecha para facilitar la visualizacion en la interfaz
        String sql = "SELECT oa.titulo, oa.instalacion, i.nombre as nombre_instalacion, i.aforo_max, oa.animador, oa.fecha, oa.descripcion " +
                     "FROM ORGANIZAR_ACTIVIDAD oa " +
                     "JOIN INSTALACION i ON oa.instalacion = i.id_instalacion " +
                     "ORDER BY oa.fecha ASC";
        return executeQuery(conn, sql);
    }

    // Metodo para recuperar las actividades filtrando por fecha y aforo máximo
    public List<Actividad> obtenerActividadesPorFechaYAforoMax(Connection conn, LocalDate fecha, int aforoMax) throws SQLException {
        String sql = "SELECT oa.titulo, oa.instalacion, i.nombre as nombre_instalacion, i.aforo_max, oa.animador, oa.fecha, oa.descripcion " +
                     "FROM ORGANIZAR_ACTIVIDAD oa " +
                     "JOIN INSTALACION i ON oa.instalacion = i.id_instalacion " +
                     "WHERE DATE(oa.fecha) = ? AND i.aforo_max <= ?";
        return executeQuery(conn, sql, fecha, aforoMax);
    }
}
