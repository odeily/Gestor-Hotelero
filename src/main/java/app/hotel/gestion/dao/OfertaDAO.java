package app.hotel.gestion.dao;

import app.hotel.gestion.model.Oferta;
import app.hotel.gestion.model.OfertaHistorial;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Accede y manipula ofertas en la base de datos
public class OfertaDAO extends BaseDAO<OfertaHistorial> {

    // Almacena resultado de registro de oferta
    public record RegistroOferta(int idOferta, int totalEnviados) {}

    // Convierte fila de BD en objeto OfertaHistorial
    @Override
    protected OfertaHistorial mapRow(ResultSet rs) throws SQLException {
        return new OfertaHistorial(
                rs.getInt("idoferta"),
                rs.getString("fecha"),
                rs.getString("estado"),
                rs.getString("descripcion")
        );
    }

    // Registra una nueva oferta y la envia a todos los clientes de esa gama
    public RegistroOferta registrarOferta(Connection conn, Oferta oferta, String dniRecepcionista) throws SQLException {
        // nueva_oferta: Inserta la oferta y obtiene su ID
        // clientes: Busca todos los clientes con reserva activa en esa gama
        // envio: Inserta la oferta en la tabla ofertar para cada cliente
        String sql =
                "WITH nueva_oferta AS (" +
                        "  INSERT INTO oferta (importe_comision, descripcion, gama_habitacion, precio_total) " +
                        "  VALUES (?, ?, ?, ?) " +
                        "  RETURNING idoferta" +
                        "), clientes AS (" +
                        "  SELECT DISTINCT r.cliente " +
                        "  FROM reserva r " +
                        "  JOIN habitacion h ON h.num_puerta = r.habitacion " +
                        "  WHERE r.fecha_inicio <= CURRENT_DATE " +
                        "    AND (r.fecha_fin IS NULL OR r.fecha_fin >= CURRENT_DATE) " +
                        "    AND UPPER(COALESCE(h.gama, '')) = UPPER(?)" +
                        "), envio AS (" +
                        "  INSERT INTO ofertar (fecha_hora, cliente, recepcionista, oferta, respuesta, medio_oferta) " +
                        "  SELECT CURRENT_TIMESTAMP, c.cliente, ?, n.idoferta, 'Pendiente', 'Buzón de la habitación' " +
                        "  FROM clientes c CROSS JOIN nueva_oferta n " +
                        "  RETURNING 1" +
                        ") " +
                        "SELECT n.idoferta AS id_oferta, COUNT(envio.*) AS total_enviados " +
                        "FROM nueva_oferta n " +
                        "LEFT JOIN envio ON true " +
                        "GROUP BY n.idoferta";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // Establece parametros para nueva_oferta (importeComision, descripcion, gamaHabitacion, precioTotal)
            pstmt.setDouble(1, oferta.importeComision());
            pstmt.setString(2, oferta.descripcion());
            pstmt.setString(3, oferta.gamaHabitacion());
            pstmt.setDouble(4, oferta.precioTotal());
            // Establece parametro para clientes (gamaHabitacion)
            pstmt.setString(5, oferta.gamaHabitacion());
            // Establece parametro para envio (dniRecepcionista)
            pstmt.setString(6, dniRecepcionista);

            try (ResultSet rs = pstmt.executeQuery()) {
                // Obtiene ID de oferta y total de clientes notificados
                if (rs.next()) {
                    int id = rs.getInt("id_oferta");
                    int total = rs.getInt("total_enviados");
                    return new RegistroOferta(id, total);
                }
            }
        }
        return null;
    }

    // Obtiene todas las gamas de habitacion disponibles
    public List<String> obtenerGamasHabitacionDisponibles(Connection conn) throws SQLException {
        String sql = "SELECT DISTINCT gama FROM habitacion WHERE gama IS NOT NULL AND TRIM(gama) <> '' ORDER BY gama";
        List<String> gamas = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                gamas.add(rs.getString("gama"));
            }
        }
        return gamas;
    }

    // Obtiene todas las ofertas enviadas a un cliente
    public List<OfertaHistorial> obtenerHistorialOfertas(Connection conn, String dniCliente) throws SQLException {
        String sql =
                "SELECT o.idoferta, " +
                        "       TO_CHAR(ofe.fecha_hora, 'YYYY-MM-DD HH24:MI') AS fecha, " +
                        "       COALESCE(ofe.respuesta, 'Pendiente') AS estado, " +
                        "       o.descripcion " +
                        "FROM ofertar ofe " +
                        "JOIN oferta o ON o.idoferta = ofe.oferta " +
                        "WHERE ofe.cliente = ? " +
                        "ORDER BY ofe.fecha_hora DESC, o.idoferta DESC";
        return executeQuery(conn, sql, dniCliente);
    }
}
