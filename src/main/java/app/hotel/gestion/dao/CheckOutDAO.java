package app.hotel.gestion.dao;


import app.hotel.gestion.model.Oferta;
import app.hotel.gestion.model.Servicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CheckOutDAO extends BaseDAO<ResultSet> {

    @Override
    protected ResultSet mapRow(ResultSet rs) throws SQLException {
        return rs; // En este caso devolvemos directamente el Resulset porque no existe tal cosa como un CheckoutDAO
    }

    public Object[] obtenerResumenEstancia(Connection conn, int idReserva) throws SQLException {
        String sql = "SELECT r.cliente, h.precio, r.fecha_inicio, r.fecha_fin " +
                "FROM RESERVA r JOIN HABITACION h ON r.habitacion = h.num_puerta " +
                "WHERE r.id_reserva = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idReserva);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    long dias = java.time.temporal.ChronoUnit.DAYS.between(
                            rs.getDate("fecha_inicio").toLocalDate(),
                            rs.getDate("fecha_fin").toLocalDate()
                    );
                    if (dias <= 0) dias = 1;
                    return new Object[]{ rs.getString("cliente"), (int)dias, rs.getDouble("precio") };
                }
            }
        }
        return null;
    }

    public List<Servicio> obtenerConsumos(Connection conn, int idReserva) throws SQLException {
        List<Servicio> lista = new ArrayList<>();
        String sql = "SELECT s.nombre_servicio, ce.fecha_hora, s.precio " +
                "FROM CARGOS_EXTRA ce JOIN SERVICIOS_HOTEL s ON ce.servicioHotel = s.id_servicio " +
                "WHERE ce.reserva = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idReserva);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    java.sql.Timestamp ts = rs.getTimestamp("fecha_hora");
                    java.time.LocalDate fecha = (ts != null) ? ts.toLocalDateTime().toLocalDate() : java.time.LocalDate.now();
                    lista.add(new Servicio(0, rs.getString("nombre_servicio"), "",  rs.getDouble("precio"), "", false, fecha));
                }
            }
        }
        return lista;
    }

    public List<Oferta> obtenerOfertasCheckOut(Connection conn, String dniCliente) throws SQLException {
        List<Oferta> lista = new ArrayList<>();
        String sql = "SELECT o.descripcion, o.importe_comision " +
                "FROM OFERTAR otr JOIN OFERTA o ON otr.oferta = o.idOferta " +
                "WHERE otr.cliente = ? AND otr.respuesta = 'Aceptada'";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dniCliente);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Oferta(0, rs.getDouble("importe_comision"), null, null, rs.getString("descripcion")));
                }
            }
        }
        return lista;
    }

    // Método para calcular el importe total de servicios con SQL y no con Java
    public double calcularTotalServiciosSQL(Connection conn, int idReserva) throws SQLException {
        String sql = "SELECT COALESCE(SUM(s.precio), 0) FROM CARGOS_EXTRA ce " +
                "JOIN SERVICIOS_HOTEL s ON ce.servicioHotel = s.id_servicio WHERE ce.reserva = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idReserva);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    // Método para calcular el importe total de las ofertas aceptadas con SQL y no con Java
    public double calcularTotalOfertasSQL(Connection conn, String dniCliente) throws SQLException {
        String sql = "SELECT COALESCE(SUM(o.importe_comision), 0) FROM OFERTAR otr " +
                "JOIN OFERTA o ON otr.oferta = o.idOferta WHERE otr.cliente = ? AND otr.respuesta = 'Aceptada'";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, dniCliente);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        }
        return 0.0;
    }

    // Método para finalizar la estancia y borrar los cargos y la reserva
    public boolean procesarCheckOutCompleto(Connection conn, int idReserva) throws SQLException {
        String sql = "DELETE FROM RESERVA WHERE id_reserva = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idReserva);
            return pstmt.executeUpdate() > 0;
        }
    }
}
