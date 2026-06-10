package app.hotel.gestion.dao;

import app.hotel.gestion.model.Reserva;
import app.hotel.gestion.model.Servicio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AnhadirCargoExtraDAO extends BaseDAO<Servicio> {

    // Sobreescribir el metodo mapRow de BaseDAO para mapear un ResultSet a un objeto Servicio, extrayendo los datos de cada columna del ResultSet y asignandolos a los atributos correspondientes del objeto Servicio
    // mapRow se utilizara entonces en los metodos heredados de BaseDAO como executeQuery o executeQuerySingle
    @Override
    protected Servicio mapRow(ResultSet rs) throws SQLException {
        return new Servicio(
                rs.getInt("id_servicio"),
                rs.getString("nombre_servicio"),
                rs.getString("descripcion"),
                rs.getDouble("precio"),
                rs.getString("categoria"),
                rs.getBoolean("disponibilidad"),
                null
        );
    }

    // Metodo para obtener una lista de servicios disponibles para cargar a una reserva
    public List<Servicio> obtenerServiciosDisponibles(Connection conn) throws SQLException {
        // Preparar la consulta SQL
        String sql = """
                SELECT id_servicio, nombre_servicio, descripcion, precio, categoria, disponibilidad
                FROM servicios_hotel
                WHERE disponibilidad = TRUE
                ORDER BY id_servicio
                """;
        // Se utiliza executeQuery heredado de BaseDAO para ejecutar la consulta y mapear los resultados a objetos Servicio utilizando el metodo mapRow
        return executeQuery(conn, sql);
    }

    // Metodo para obtener el servicio por su identificador, verificando nuevamente que este disponible en ese momento
    public Servicio obtenerServicioDisponiblePorId(Connection conn, int idServicio) throws SQLException {
        // Preparar la consulta SQL
        String sql = """
                SELECT id_servicio, nombre_servicio, descripcion, precio, categoria, disponibilidad
                FROM servicios_hotel
                WHERE id_servicio = ?
                  AND disponibilidad = TRUE
                """;
        // Ejecutar la consulta utilizando el metodo executeQuerySingle heredado de BaseDAO
        // Devuelve un objeto Servicio si se encuentra, o null si no se encuentra o no esta disponible
        return executeQuerySingle(conn, sql, idServicio);
    }

    // Metodo para obtener la reserva activa asociada a una habitacion en el momento actual
    public Reserva obtenerReservaActivaPorHabitacion(Connection conn, int numHabitacion) throws SQLException {
        // Preparar la consulta SQL
        String sql = """
                SELECT id_reserva, cliente, habitacion, fecha_inicio, fecha_fin, metodo_pago
                FROM reserva
                WHERE habitacion = ?
                  AND fecha_inicio <= CURRENT_DATE
                  AND (fecha_fin IS NULL OR fecha_fin >= CURRENT_DATE)
                ORDER BY fecha_inicio DESC, id_reserva DESC
                LIMIT 1
                """;

        // Ejecutar la consulta y devolver el resultado en un objeto (modelo) Reserva
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, numHabitacion); // Establecer el numero de habitacion como parametro de la consulta
            try (ResultSet rs = pstmt.executeQuery()) {
                if (!rs.next()) {   // Si tras ejecutar la consulta no se obtiene ningun resultado, devolver null
                    return null;
                }

                // Convertir las fechas obtenidas de la consulta (que son de tipo java.sql.Date) a LocalDate, teniendo en cuenta que pueden ser null
                // Si la fecha de inicio o fin es null en la base de datos, se asigna null a las variables correspondientes, en lugar de intentar convertirlas a LocalDate
                Date fechaInicioSql = rs.getDate("fecha_inicio");
                Date fechaFinSql = rs.getDate("fecha_fin");
                LocalDate fechaInicio = (fechaInicioSql != null) ? fechaInicioSql.toLocalDate() : null;
                LocalDate fechaFin = (fechaFinSql != null) ? fechaFinSql.toLocalDate() : null;

                // Devolver al Servicio todos los datos de la reserva activa obtenida, incluyendo las fechas convertidas a LocalDate
                return new Reserva(
                        rs.getInt("id_reserva"),
                        rs.getString("cliente"),
                        rs.getInt("habitacion"),
                        fechaInicio,
                        fechaFin,
                        rs.getString("metodo_pago")
                );
            }
        }
    }

    // Metodo para contar el numero de huespedes que se alojan en una reserva, incluyendo tanto al cliente titular de la reserva como a los posibles acompañantes alojados
    public int contarHuespedesReserva(Connection conn, int idReserva) throws SQLException {
        // Preparar la consulta SQL
        String sql = """
                SELECT COUNT(DISTINCT dni) AS total
                FROM (
                    SELECT r.cliente AS dni
                    FROM reserva r
                    WHERE r.id_reserva = ?
                    UNION
                    SELECT a.cliente AS dni
                    FROM alojar a
                    WHERE a.reserva = ?
                ) huespedes
                """;

        // Ejecutar la consulta y devolver el resultado, el numero de huespedes de la reserva, como un entero
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idReserva); // Establecer el identificador de la reserva
            pstmt.setInt(2, idReserva); // Volver a establecerlo para el segundo parametro de la consulta
            try (ResultSet rs = pstmt.executeQuery()) {
                return (rs.next()) ? rs.getInt("total") : 0;    // Si se obtiene el resultado, devolver el numero, sino, devolver 0
            }
        }
    }

    // Metodo para insertar en la base de datos un cargo extra por cada huesped alojado en una reserva, asociado a un servicio concreto
    public boolean insertarCargosExtraPorHuespedes(Connection conn, int idReserva, int idServicio, int cantidadHuespedes) throws SQLException {
        // Verificar validez de la cantidad de huespedes
        if (cantidadHuespedes <= 0) {
            return false;
        }

        // Preparar la consulta SQL
        String sql = """
                INSERT INTO cargos_extra (fecha_hora, reserva, servicioHotel)
                VALUES (CURRENT_TIMESTAMP, ?, ?)
                """;

        // Ejecutar la consulta utilizando un batch insertar para insertar una fila por cada huesped alojado
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < cantidadHuespedes; i++) {
                pstmt.setInt(1, idReserva); // Establecer el identificador de la reserva como parametro de la consulta
                pstmt.setInt(2, idServicio);    // Lo mismo para el identificador del servicio
                pstmt.addBatch();   // Agregar la consulta preparada al batch para ejecutar todas las inserciones juntas al final
            }
            int[] resultados = pstmt.executeBatch();    // Ejecutar el batch de inserciones, devuelve un array con el resultado de cada insercion
            return resultados.length == cantidadHuespedes;  // Si el numero de inserciones realizadas coincide con la cantidad de huespedes, se considera que la operacion ha sido exitosa y se devuelve true, sino, se devuelve false
        }
    }
}
