package app.hotel.gestion.dao;

import app.hotel.gestion.model.Empleado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// DAO para ejecutar todas las operaciones relacionadas con los Limpiadores comunicandose con la base de datos
public class LimpiadorDAO extends BaseDAO<Empleado> {

    // Clase interna para representar la carga de trabajo de un limpiador
    // Es creada para almacenar los datos necesarios para mostrar la carga de trabajo, pues estos datos se deben extraer de diferentes tablas
    // (LIMPIADOR, ACCESO_LIMPIADOR, LIMPIAR_HABITACION, LIMPIAR_INSTALACION) y no encajan directamente con el modelo de Empleado
    public record CargaTrabajoLimpiador(
            String dni,
            String nombre,
            String disponibilidad,
            int limpiezasRecientes
    ) {}

    // Metodo para obtener la carga de trabajo de todos los limpiadores en un intervalo de tiempo determinado
    public List<CargaTrabajoLimpiador> obtenerCargaTrabajoLimpiadores(Connection conn, String intervalo) throws SQLException {
        // Primeramente se debe obtener la fecha limite del intervalo, para poder contar las limpiezas realizadas por cada limpiador desde esa fecha hasta hoy
        // Utilizamos un switch para determinar la fecha limite segun el intervalo seleccionado
        String fechaCondicion = switch (intervalo.toUpperCase()) {
            case "DÍA", "DIA" -> "CURRENT_DATE";
            case "SEMANA" -> "CURRENT_DATE - INTERVAL '7 days'";
            case "MES" -> "CURRENT_DATE - INTERVAL '1 month'";
            case "AÑO", "ANO" -> "CURRENT_DATE - INTERVAL '1 year'";
            default -> "CURRENT_DATE";
        };

        // Preparar la consulta SQL
        // Se extrae el DNI, el nombre completo concatenando nombre y apellidos, disponibilidad actual y numero de limpiezas realizadas desde la fecha limite calculada anteriormente
        String sql = "SELECT l.dni, " +
                "CONCAT(l.nombre, ' ', COALESCE(l.apellido1, ''), ' ', COALESCE(l.apellido2, '')) AS nombre, " +
                "CASE WHEN EXISTS (SELECT 1 FROM ACCESO_LIMPIADOR al WHERE al.limpiador = l.dni AND DATE(al.fecha_hora_entrada) = CURRENT_DATE AND al.fecha_hora_salida IS NULL) " +
                "THEN 'DISPONIBLE' ELSE 'NO DISPONIBLE' END AS disponibilidad, " +
                "(SELECT COUNT(*) FROM LIMPIAR_HABITACION h WHERE h.limpiador = l.dni AND h.fecha_hora >= " + fechaCondicion + ") + " +
                "(SELECT COUNT(*) FROM LIMPIAR_INSTALACION i WHERE i.limpiador = l.dni AND i.fecha_hora >= " + fechaCondicion + ") AS limpiezas_recientes " +
                "FROM LIMPIADOR l ORDER BY limpiezas_recientes DESC, l.nombre ASC";

        // Ejecutar la consulta y mapear los resultados en una lista de objetos CargaTrabajoLimpiador para devolver al servicio
        List<CargaTrabajoLimpiador> resultados = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) { // Mientras haya resultados, se crea un nuevo objeto CargaTrabajoLimpiador con los datos obtenidos de la consulta y se añade a la lista de resultados
                resultados.add(new CargaTrabajoLimpiador(
                        rs.getString("dni"),
                        rs.getString("nombre").trim(),
                        rs.getString("disponibilidad"),
                        rs.getInt("limpiezas_recientes")
                ));
            }
        }
        return resultados;  // Devolver la lista de cargas de trabajo de los limpiadores para el intervalo seleccionado
    }

    // Sobreescritura del metodo mapRow para transformar cada fila del ResultSet en un objeto Empleado
    // Se mapea la fecha de contratación de SQL a LocalDate, y se asignan null a los campos que no se usan para los limpiadores (departamento, puesto, etc.)
    @Override
    protected Empleado mapRow(ResultSet rs) throws SQLException {
        java.sql.Date sqlDate = rs.getDate("fecha_contratacion");
        java.time.LocalDate fechaContratacion = (sqlDate != null) ? sqlDate.toLocalDate() : null;

        return new Empleado(
                rs.getString("dni"),
                rs.getString("nombre"),
                rs.getString("apellido1"),
                rs.getString("apellido2"),
                rs.getString("telefono"),
                rs.getString("direccion"),
                rs.getString("correo_electronico"),
                null, 
                null, 
                fechaContratacion, 
                rs.getDouble("sueldo_anual"), 
                null, 
                rs.getString("tipo")
        );
    }

    // Metodo para obtener el listado completo de limpiadores registrados en el sistema, utilizado para mostrarlo en la ventana de gestion de limpiadores
    public List<Empleado> obtenerListadoLimpiadores(Connection conn) throws SQLException {
        // Se almacena la consulta en un String y se utiliza el metodo executeQuery heredado de BaseDAO para ejecutarla y mapear los resultados a objetos Empleado usando el metodo mapRow sobre cada fila del ResultSet
        String sql = "SELECT 'LIMPIADOR' as tipo, dni, nombre, apellido1, apellido2, telefono, correo_electronico, direccion, fecha_contratacion, sueldo_anual FROM LIMPIADOR ORDER BY nombre";
        return executeQuery(conn, sql);
    }

    // Metodo para eliminar un limpiador del sistema, utilizado en la ventana de gestion de limpiadores
    public boolean eliminarLimpiador(Connection conn, String dni) throws SQLException {
        // sql almacena la instruccion de borrado y se utiliza el metodo executeUpdate heredado de BaseDAO para ejecutarla
        String sql = "DELETE FROM LIMPIADOR WHERE dni = ?";
        return executeUpdate(conn, sql, dni);
    }


    // Metodo para registrar una limpieza realizada por un limpiador, ya sea de habitaciones o instalaciones, dependiendo del tipo de limpieza indicado
    public boolean registrarLimpieza(Connection conn, String tipoLimpieza, String dniLimpiador, List<Integer> ids) throws SQLException {
        // Declaracion de variables para determinar la tabla y columna a usar segun el tipo de limpieza (habitacion o instalacion)
        String tabla;
        String columnaId;

        // Se asigna la tabla y columnaId dependiendo del tipo de limpieza, si el tipo no es valido se retorna false
        if ("HABITACION".equals(tipoLimpieza)) {
            tabla = "LIMPIAR_HABITACION";
            columnaId = "habitacion";
        } else if ("INSTALACION".equals(tipoLimpieza)) {
            tabla = "LIMPIAR_INSTALACION";
            columnaId = "instalacion";
        } else {
            return false;
        }

        // Si se asignan la tabla y la columna correctamente, se llama al metodo para registrar la limpieza
        return registrarLimpiezaEnTabla(conn, dniLimpiador, ids, tabla, columnaId);
    }


    // Metodo para ejecutar el registro (inserciones) de limpieza en la base de datos
    private boolean registrarLimpiezaEnTabla(Connection conn, String dniLimpiador, List<Integer> ids, String tabla, String columnaId) throws SQLException {
        // El SQL se construye dinamicamente para insertar en la tabla correspondiente (LIMPIAR_HABITACION o LIMPIAR_INSTALACION) y usar la columna de ID adecuada (habitacion o instalacion)
        String sql = "INSERT INTO " + tabla + " (fecha_hora, " + columnaId + ", limpiador) VALUES (CURRENT_TIMESTAMP, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Establecer los parametros para cada ID (numero de puerta o ID de instalación) y el DNI del limpiador, y agregar a batch
            for (Integer id : ids) {
                pstmt.setInt(1, id);
                pstmt.setString(2, dniLimpiador);
                pstmt.addBatch();
            }
            int[] resultados = pstmt.executeBatch();   // Batch permite ejecutar todas las inserciones en una sola llamada en vez de hacer inserts separados
            return (resultados.length == ids.size());  // Si el numero de inserciones obtenidas coincide con el numero de IDs que se querian insertar, se considera que la operacion fue exitosa
        }
    }


    // Devuelve una lista con los numeros de las habitaciones que ya han sido limpiadas hoy por cualquier limpiador
    // Se usa para desactivar las casillas de la interfaz y evitar registros dobles.
    public List<Integer> obtenerHabitacionesLimpiadasHoy(Connection conn) throws SQLException {
        return obtenerLimpiadasHoy(conn, "LIMPIAR_HABITACION", "habitacion");
    }


    // Devuelve una lista con los IDs de las instalaciones que ya han sido limpiadas hoy por cualquier limpiador
    // Misma funcionalidad que lo anterior, desactivar casillas de la interfaz
    public List<Integer> obtenerInstalacionesLimpiadasHoy(Connection conn) throws SQLException {
        return obtenerLimpiadasHoy(conn, "LIMPIAR_INSTALACION", "instalacion");
    }


    // Consulta las zonas (habitaciones o instalaciones) que ya han sido limpiadas en el dia actual
    // Utilizada en la vista de "Registrar Limpieza Habitaciones/Instalaciones", permite saber las zonas que ya han sido limpiadas para deshabilitarlas
    // (se ponen en gris), evitando registros duplicados por parte de los Limpiadores
    private List<Integer> obtenerLimpiadasHoy(Connection conn, String tabla, String columnaId) throws SQLException {
        List<Integer> limpiadas = new ArrayList<>();

        // Filtramos los registros cuya fecha coincida con la fecha actual del sistema (CURRENT_DATE)
        String sql = "SELECT " + columnaId + " FROM " + tabla + " WHERE DATE(fecha_hora) = CURRENT_DATE";
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {     // Ejecutar la consulta y obtener el ResultSet
            while (rs.next()) {
                limpiadas.add(rs.getInt(columnaId));    // Iterar sobre el ResultSet y añadirlo a la lista de limpiadas
            }
        }
        return limpiadas;
    }
}
