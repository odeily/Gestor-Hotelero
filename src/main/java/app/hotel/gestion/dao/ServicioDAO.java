package app.hotel.gestion.dao;

import app.hotel.gestion.model.Servicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAO extends BaseDAO<Servicio> {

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

    // Metodo que recupera el listado de servicios ofrecidos por el hotel
    // Al recibir la conexion como parametro se puede emplear en transacciones mas amplias gestionadas por el service
    public List<Servicio> obtenerListadoServiciosTransaccion(Connection conn) throws SQLException {
        String sql = "SELECT id_servicio, nombre_servicio, descripcion, precio, categoria, disponibilidad FROM SERVICIOS_HOTEL";
        List<Servicio> lista = new ArrayList<>();

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapRow(rs));
            }
        }
        return lista;
    }
}
