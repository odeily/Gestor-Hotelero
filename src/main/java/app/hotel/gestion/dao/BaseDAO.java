package app.hotel.gestion.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;
import java.sql.Timestamp;

// Clase abstracta de la que heredan todods los DAOs
public abstract class BaseDAO<T> {

    // Metodo que los DAOs específicos deben implementar
    // Debe retornar el objeto correspondiente al DAO (ej: Recepcionista para
    // DAORecepcionista)
    // El metodo en el que se apoyan los demás para trabajar con las tuplas de una
    // relacion
    // Toma una fila del ResultSet dado y devuelve el objeto completo
    protected abstract T mapRow(ResultSet rs) throws SQLException;

    // Ejecuta una consulta SELECT y devuelve una lista de resultados como objetos
    // (Clientes,Empleados,...), mapeados con mapRow
    protected List<T> executeQuery(Connection conn, String sql, Object... params) throws SQLException {
        List<T> results = new ArrayList<>();
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {    // Creamos el preparedStatement
            setParameters(pstmt, params);                               // Cargamos todos los parametros sobre los que aplicaremos cambios
            try (ResultSet rs = pstmt.executeQuery()) {                 // Ejecutamos el preparedStatement
                while (rs.next()) {                                     // Por fila de la tupla resultante la convertimos en el objeto concreto
                    results.add(mapRow(rs));
                }
            }
        }
        return results;
    }

    // Ejecuta una consulta SELECT que espera un único resultado.
    // Si la consulta devuelve múltiples registros, solo se retornará el primero
    protected T executeQuerySingle(Connection conn, String sql, Object... params) throws SQLException {
        // Se ejecuta la operacion basica
        List<T> results = executeQuery(conn, sql, params);
        // Comprobamos si la consulta devuelve un solo registro
        if (!results.isEmpty()) {
            return results.get(0);
        }
        return null;
    }

    // Metodo para ejecutar una actualizacion sobre una tupla cualquiera
    protected boolean executeUpdate(Connection conn, String sql, Object... params) throws SQLException {
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {    // Creamos un PreparedStatement
            setParameters(pstmt, params);       // Definimos los parametros de actualizacion con el metodo auxiliar
            return pstmt.executeUpdate() > 0;   // Ejecutamos la actualizacion y validamos si la operacion fue bien
        }
    }

    // Metodo auxiliar para inyectar dinámicamente los parámetros al PreparedStatement
    // Cuando se realiza, por ejemplo, una actualizacion, hay que definir el tipo al que perteneces los parametros
    protected void setParameters(PreparedStatement pstmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object param = params[i];
            int index = i + 1; // Los parámetros en JDBC empiezan en 1

            if (param == null) {
                // Manejo de valores nulos
                pstmt.setNull(index, Types.NULL);
            } else if (param instanceof LocalDate) {
                // Conversión de LocalDate a Date
                pstmt.setDate(index, Date.valueOf((LocalDate) param));
            } else if (param instanceof LocalDateTime) {
                // Conversión de LocalDateTime a Timestamp
                pstmt.setTimestamp(index, Timestamp.valueOf((LocalDateTime) param));
            } else {
                // Para el resto de tipos String, Integer, Double, etc. usamos setObject
                pstmt.setObject(index, param);
            }
        }
    }
}
