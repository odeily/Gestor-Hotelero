package app.hotel.gestion.service;

import app.hotel.gestion.dao.ServicioDAO;
import app.hotel.gestion.model.Servicio;
import app.hotel.gestion.util.TransactionManager;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;


public class ServicioService {

    private ServicioDAO servicioDAO;

    public ServicioService() {
        this.servicioDAO = new ServicioDAO();
    }

    // Metodo para recuperar la lista de servicios del catalogo

    public List<Servicio> obtenerListadoServicios() {
        try {
            // Aislamiento READ_COMMITTED porque es una transacción de solo lectura
            // La ejecucion va al TRANSACTION_MANAGER para que la conexion se cierre correctamente
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> servicioDAO.obtenerListadoServiciosTransaccion(conn)
            );
        } catch (Exception e) {
            // En caso de error devolvemos una lista vacia
            System.err.println("Error en transacción al listar servicios: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}