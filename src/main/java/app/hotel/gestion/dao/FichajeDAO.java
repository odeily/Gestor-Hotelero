package app.hotel.gestion.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

// Accede y manipula entrada/salida en la base de datos
public class FichajeDAO extends BaseDAO<Integer> {

    // Convierte fila de BD en numero (para contar registros)
    @Override
    protected Integer mapRow(ResultSet rs) throws SQLException {
        return rs.getInt("total");
    }

    // Verifica si hay un fichaje abierto
    public boolean tieneFichajeAbierto(java.sql.Connection conn, String rol, String dni) throws SQLException {
        String tabla = obtenerTablaPorRol(rol);
        String columnaEmpleado = obtenerColumnaEmpleadoPorRol(rol);
        String sql = "SELECT COUNT(*) AS total FROM " + tabla + " WHERE " + columnaEmpleado + " = ? AND fecha_hora_salida IS NULL";

        List<Integer> list = executeQuery(conn, sql, dni);
        return !list.isEmpty() && list.get(0) > 0;
    }

    // Registra entrada de empleado (crea nueva fila de fichaje)
    public boolean registrarEntrada(java.sql.Connection conn, String rol, String dni, LocalDateTime fechaHoraEntrada) throws SQLException {
        String tabla = obtenerTablaPorRol(rol);
        String columnaEmpleado = obtenerColumnaEmpleadoPorRol(rol);
        // SQL que inserta entrada SOLO si no existe un fichaje abierto (sin salida) del empleado
        // Esto previene dobles entradas
        String sql = "INSERT INTO " + tabla + " (" + columnaEmpleado + ", fecha_hora_entrada, fecha_hora_salida) " +
                "SELECT ?, ?, NULL " +
                "WHERE NOT EXISTS (" +
                "  SELECT 1 FROM " + tabla + " WHERE " + columnaEmpleado + " = ? AND fecha_hora_salida IS NULL" +
                ")";

        return executeUpdate(conn, sql, dni, fechaHoraEntrada, dni);
    }

    // Registra salida de empleado
    public boolean registrarSalida(java.sql.Connection conn, String rol, String dni, LocalDateTime fechaHoraSalida) throws SQLException {
        String tabla = obtenerTablaPorRol(rol);
        String columnaEmpleado = obtenerColumnaEmpleadoPorRol(rol);
        // Actualiza solo el fichaje mas reciente sin salida registrada
        // Usa MAX(fecha_hora_entrada) para encontrar el ultimo fichaje abierto
        String sql = "UPDATE " + tabla +
                " SET fecha_hora_salida = ? " +
                " WHERE " + columnaEmpleado + " = ? " +
                "   AND fecha_hora_entrada = (" +
                "       SELECT MAX(fecha_hora_entrada) FROM " + tabla +
                "       WHERE " + columnaEmpleado + " = ? AND fecha_hora_salida IS NULL" +
                "   )";

        return executeUpdate(conn, sql, fechaHoraSalida, dni, dni);
    }

    // Obtiene tabla de fichaje segun el rol del empleado
    private String obtenerTablaPorRol(String rol) {
        // Cada rol tiene su tabla de fichaje
        return switch (rol) {
            case "ANIMADOR" -> "acceso_animador";
            case "LIMPIADOR" -> "acceso_limpiador";
            case "RECEPCIONISTA" -> "acceso_recepcionista";
            default -> throw new IllegalArgumentException("Rol no soportado para fichaje: " + rol);
        };
    }

    // Obtiene nombre de columna del empleado segun su rol
    private String obtenerColumnaEmpleadoPorRol(String rol) {
        return switch (rol) {
            case "ANIMADOR" -> "animador";
            case "LIMPIADOR" -> "limpiador";
            case "RECEPCIONISTA" -> "recepcionista";
            default -> throw new IllegalArgumentException("Rol no soportado para fichaje: " + rol);
        };
    }
}
