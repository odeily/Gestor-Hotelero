package app.hotel.gestion.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
// Clase encargada de generar las sentencias SQL usadas por los recepcionistas
public class RecepcionistaDAO extends BaseDAO<String> {

    @Override
    protected String mapRow(ResultSet rs) throws SQLException {
        return rs.getString("nombre");
    }
// Metodo que forma la sentencia SQL que comprueba si existe un nombre asociado a un dni y una clave
    public String validarLogin(Connection conn, String dni, String clave) throws SQLException {
        String sql = "SELECT nombre FROM RECEPCIONISTA WHERE dni = ? AND clave = ?";
        return executeQuerySingle(conn, sql, dni, clave);
    }
}
