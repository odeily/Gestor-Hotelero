package app.hotel.gestion.dao;

import app.hotel.gestion.util.PasswordUtil;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

// Este DAO se encarga de la seguridad mediante login
public class LoginDAO extends BaseDAO<String[]> {

    // Transformamos la fila de la base de datos en un array de strings con la info básica del usuario
    @Override
    protected String[] mapRow(ResultSet rs) throws SQLException {
        String rol = rs.getString("rol");
        String nombre = rs.getString("nombre");
        String permisos = rs.getString("permisosBD");
        String claveBD = rs.getString("clave"); // El hash de la contraseña que está guardado
        return new String[]{rol, nombre, permisos, claveBD};
    }

    // Busca al usuario en todas las tablas posibles a la vez
    public String[] validarLoginMultiusuario(Connection conn, String dni, String claveIntroducida) throws SQLException {
        // Consultamos las tres tablas (recepcionista, limpiador, animador) usando el DNI como filtro
        String sql =
                "SELECT 'RECEPCIONISTA' AS rol, nombre, permisosBD, clave FROM recepcionista WHERE dni = ? " +
                        "UNION " +
                        "SELECT 'LIMPIADOR' AS rol, nombre, permisosBD, clave FROM limpiador WHERE dni = ? " +
                        "UNION " +
                        "SELECT 'ANIMADOR' AS rol, nombre, permisosBD, clave FROM animador WHERE dni = ?";

        // Pasamos el DNI tres veces, una por cada '?' de la consulta UNION
        List<String[]> resultados = executeQuery(conn, sql, dni, dni, dni);

        if (!resultados.isEmpty()) {
            String[] fila = resultados.get(0);
            String hashDeBD = fila[3]; // Recuperamos el hash de la columna 'clave'

            // Usamos la utilidad de passwords para comparar la clave escrita con el hash de la base de datos
            if (PasswordUtil.verificar(claveIntroducida, hashDeBD)) {
                // Si coincide, devolvemos solo lo que le interesa al SessionManager (sin el hash)
                return new String[]{fila[0], fila[1], fila[2]}; // rol, nombre, permisos
            }
        }
        // Si no hay resultados o la clave no coincide, el login falla
        return null;
    }

    // Permite actualizar la contraseña de un usuario en su tabla correspondiente
    public boolean cambiarClave(Connection conn, String dni, String rol, String nuevaClave) throws SQLException {
        String tabla;
        // Determinamos qué tabla tocar según el rol que tenga el usuario en su sesión
        switch (rol.toUpperCase()) {
            case "RECEPCIONISTA": tabla = "RECEPCIONISTA"; break;
            case "LIMPIADOR":    tabla = "LIMPIADOR";    break;
            case "ANIMADOR":     tabla = "ANIMADOR";     break;
            default:
                System.err.println("Rol desconocido para cambio de clave: " + rol);
                return false;
        }

        // Preparamos el UPDATE y, hasheamos la nueva clave antes de guardarla
        String sql = "UPDATE " + tabla + " SET clave = ? WHERE dni = ?";
        return executeUpdate(conn, sql, PasswordUtil.hashear(nuevaClave), dni);
    }
}