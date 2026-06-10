package app.hotel.gestion.dao;

import app.hotel.gestion.model.Empleado;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.sql.Date;
import java.time.LocalDate;
// Clase que se encarga de formar las sentencias SQL relacionadas con los animadores
public class AnimadorDAO extends BaseDAO<Empleado> {
    //Toma una fila del ResultSet dado y la convierte en un objeto concreto 'Animador'
    @Override
    protected Empleado mapRow(ResultSet rs) throws SQLException {
        // Convetimos el tipo de dato de la fecha de Date a LocalDate, mas facil de manejar
        Date sqlDate = rs.getDate("fecha_contratacion");
        LocalDate fechaContratacion = (sqlDate != null) ? sqlDate.toLocalDate() : null;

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

    // Metodo que forma la sentencia SQL que obtiene los datos de los animadores, dejando fuera datos privados
    public List<Empleado> obtenerListadoAnimadores(Connection conn) throws SQLException {
        String sql = "SELECT 'ANIMADOR' as tipo, dni, nombre, apellido1, apellido2, telefono, correo_electronico, direccion, fecha_contratacion, sueldo_anual FROM ANIMADOR ORDER BY nombre";
        return executeQuery(conn, sql);
    }

    // Metodo que se encarga de formar la sentencia SQL que elimina un animador segun su DNI
    public boolean eliminarAnimador(Connection conn, String dni) throws SQLException {
        String sql = "DELETE FROM ANIMADOR WHERE dni = ?";
        return executeUpdate(conn, sql, dni);
    }
}
