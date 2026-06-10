package app.hotel.gestion.dao;

import app.hotel.gestion.model.Instalacion;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

// El DAO se encarga exclusivamente de las sentencias SQL. Hereda de BaseDAO para usar executeQuery y executeUpdate.
public class InstalacionDAO extends BaseDAO<Instalacion> {

    // Explica al sistema cómo convertir una fila de la base de datos en un objeto Java
    @Override
    protected Instalacion mapRow(ResultSet rs) throws SQLException {
        return new Instalacion(
                rs.getInt("id_instalacion"), // Columna en la base de datos
                rs.getString("nombre"),      // Nombre de la zona
                rs.getInt("aforo_max")       // Límite de personas por seguridad
        );
    }

    // Inserta una nueva instalación. El ID no se pasa porque la base de datos lo suele generar sola.
    public boolean registrarInstalacion(Connection conn, Instalacion instalacion) throws SQLException {
        String sql = "INSERT INTO INSTALACION (nombre, aforo_max) VALUES (?, ?)";
        return executeUpdate(conn, sql, instalacion.nombre(), instalacion.aforoMax());
    }

    // Trae todo el listado de la tabla sin filtros
    public List<Instalacion> obtenerTodasLasInstalaciones(Connection conn) throws SQLException {
        String sql = "SELECT id_instalacion, nombre, aforo_max FROM INSTALACION";
        return executeQuery(conn, sql);
    }

    // Busca instalaciones que cumplan con un mínimo de capacidad
    public List<Instalacion> obtenerInstalacionesPorAforoYPoderParticipar(Connection conn, int aforoRequerido) throws SQLException {
        String sql = "SELECT id_instalacion, nombre, aforo_max " +
                "FROM INSTALACION " +
                "WHERE aforo_max >= ?";
        return executeQuery(conn, sql, aforoRequerido);
    }

    // Modifica los datos de una instalación. Retorna 1 si tuvo éxito o 0 si no encontró el ID.
    public int actualizarInstalacion(Connection conn, Instalacion instalacion) throws SQLException {
        String sql = "UPDATE INSTALACION SET nombre = ?, aforo_max = ? WHERE id_instalacion = ?";
        // Convertimos el booleano de executeUpdate a int para que el Service sepa cuántas filas cambiaron
        return executeUpdate(conn, sql, instalacion.nombre(), instalacion.aforoMax(), instalacion.idInstalacion()) ? 1 : 0;
    }

    // Busca una instalación concreta por su nombre.
    public Instalacion obtenerInstalacionPorNombre(Connection conn, String nombre) throws SQLException {
        String sql = "SELECT id_instalacion, nombre, aforo_max FROM INSTALACION WHERE nombre = ?";
        return executeQuerySingle(conn, sql, nombre); // Devuelve un solo objeto o null
    }

    // Borra el registro físicamente de la tabla por su ID primaria
    public int eliminarInstalacion(Connection conn, int idInstalacion) throws SQLException {
        String sql = "DELETE FROM INSTALACION WHERE id_instalacion = ?";
        return executeUpdate(conn, sql, idInstalacion) ? 1 : 0;
    }
}