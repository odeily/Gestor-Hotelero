package app.hotel.gestion.util;

import java.sql.Connection;
// Interfaz funcional el la que se apoya TransactionManager para ejecutar las transacciones
@FunctionalInterface
public interface TransactionAction<T> {
    T execute(Connection conn) throws Exception;
}
