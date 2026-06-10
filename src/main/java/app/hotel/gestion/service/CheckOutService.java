package app.hotel.gestion.service;

import app.hotel.gestion.dao.CheckOutDAO;
import app.hotel.gestion.model.Oferta;
import app.hotel.gestion.model.Servicio;
import app.hotel.gestion.util.TransactionManager;
import java.sql.Connection;
import java.util.List;

public class CheckOutService {
    private CheckOutDAO checkOutDAO = new CheckOutDAO();
    // Metodo que devuelve un array de objetos { String cliente, int dia, doble precio }
    // esto nos permite ver la informacion del clinete y la habitacion reservada
    public Object[] obtenerResumenEstancia(int idReserva) {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> checkOutDAO.obtenerResumenEstancia(conn, idReserva)
            );
        } catch (Exception e) {
            return null;
        }
    }
    // Obtenemos una lista con la informacion asociada a cada consumo
    // realizado por el clinete durante su estancia
    public List<Servicio> obtenerConsumos(int idReserva) {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> checkOutDAO.obtenerConsumos(conn, idReserva)
            );
        } catch (Exception e) {
            return List.of();
        }
    }
    // Metodo para obtener las ofertas aceptadas por un cliente
    // para luego pagarlas en el checkout (o que se le descuente)
    public List<Oferta> obtenerOfertasCheckOut(String dniCliente) {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> checkOutDAO.obtenerOfertasCheckOut(conn, dniCliente)
            );
        } catch (Exception e) {
            return List.of();
        }
    }
    // Metodo para obtener el numero total de servicios
    // contratados por un cliente
    public double obtenerTotalServicios(int idReserva) {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> checkOutDAO.calcularTotalServiciosSQL(conn, idReserva)
            );
        } catch (Exception e) {
            return 0.0;
        }
    }
    // Metodo para obtener el numero total de ofertas
    // contratadas por un clinete
    public double obtenerTotalOfertas(String dniCliente) {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> checkOutDAO.calcularTotalOfertasSQL(conn, dniCliente)
            );
        } catch (Exception e) {
            return 0.0;
        }
    }

    // Para esta transacción empleamos serializable
    // Metodo destinado a finalizar la estancia de un usuario
    public boolean finalizarEstancia(int idReserva) {
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> {
                return checkOutDAO.procesarCheckOutCompleto(conn, idReserva);
            });
        } catch (Exception e) {
            System.err.println("Error en la transacción de Check-Out: " + e.getMessage());
            return false;
        }
    }
}
