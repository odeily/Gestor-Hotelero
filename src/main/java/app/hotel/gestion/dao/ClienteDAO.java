package app.hotel.gestion.dao;

import app.hotel.gestion.model.Cliente;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.sql.Date;
import java.time.LocalDate;
public class ClienteDAO extends BaseDAO<Cliente> {

    @Override
    protected Cliente mapRow(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("fecha_nacimiento");
        LocalDate fechaNac = (sqlDate != null) ? sqlDate.toLocalDate() : null;

        return new Cliente(
                rs.getString("dni"),
                rs.getString("nombre"),
                rs.getString("apellido1"),
                rs.getString("apellido2"),
                rs.getString("telefono"),
                rs.getString("direccion"),
                rs.getString("correo_electronico"),
                fechaNac,
                rs.getString("pais_origen"),
                rs.getString("sexo")
        );
    }

    public boolean registrarCliente(Connection conn, Cliente cliente) throws SQLException {
        String sql = "INSERT INTO CLIENTE (dni, nombre, apellido1, apellido2, telefono, direccion, " +
                "correo_electronico, fecha_nacimiento, pais_origen, sexo) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        return executeUpdate(conn, sql,
                cliente.dni(), 
                cliente.nombre(), 
                cliente.apellido1(), 
                (cliente.apellido2() != null && !cliente.apellido2().isEmpty()) ? cliente.apellido2() : null,
                cliente.telefono(), 
                cliente.direccion(), 
                cliente.correoElectronico(), 
                cliente.fechaNacimiento(), 
                cliente.paisOrigen(), 
                cliente.sexo());
    }

    public List<Cliente> obtenerListadoClientes(Connection conn) throws SQLException {
        String sql = "SELECT * FROM CLIENTE";
        return executeQuery(conn, sql);
    }

    public int eliminarClientePorDNI(Connection conn, String dni) throws SQLException {
        String sql = "DELETE FROM CLIENTE WHERE dni = ?";
        return executeUpdate(conn, sql, dni) ? 1 : 0;
    }
}
