package app.hotel.gestion.service;

import app.hotel.gestion.dao.AnimadorDAO;
import app.hotel.gestion.model.Empleado;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.util.List;

public class AnimadorService {

    private AnimadorDAO animadorDAO = new AnimadorDAO();

    // Metodo para recuperar la lista de empleados con rol de animador
    // El aislamiento es READ_COMMITED porque es una transaccion de solo lectura
    public List<Empleado> obtenerListadoAnimadores() {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> animadorDAO.obtenerListadoAnimadores(conn)
            );
        } catch (Exception e) {
            // En caso de error devolvemos una lista inmutable vacia
            return List.of();
        }
    }

    // Metodo para eliminar a un empleado con rol de animador del sistema permanentemente
    // El aislamiento es SERIALIZABLE al ser una transaccion que implica una escritura, esto impide que
    // otras transacciones modifiquen o lean el registro del empleado mientras se procesa su eliminación
    public boolean eliminarAnimador(String dni) {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_SERIALIZABLE,
                    conn -> animadorDAO.eliminarAnimador(conn, dni)
            );
        } catch (Exception e) {
            // En caso de fallo se captura el error y se informa
            return false;
        }
    }
}
