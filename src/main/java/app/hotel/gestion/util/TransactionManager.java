package app.hotel.gestion.util;

import java.sql.Connection;
import java.sql.SQLException;
// Clase diseñada para realizar transacciones
public class TransactionManager {
    // Metodo unico para apoyar a los DAOs en la ejecucion de transacciones
    public static <T> T executeTransaction(int isolationLevel, TransactionAction<T> action) throws Exception {
        Connection conn = null;
        try {
            conn = ConexionDB.obtenerConexion();
            conn.setAutoCommit(false);
            conn.setTransactionIsolation(isolationLevel);

            //Aqui se ejecuta el codigo de la transaccion
            T result = action.execute(conn);

            conn.commit();
            return result;

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error en rollback: " + rollbackEx.getMessage());
                }
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    System.err.println("Error al cerrar conexión: " + closeEx.getMessage());
                }
            }
        }
    }
}
