package app.hotel.gestion.service;

import app.hotel.gestion.dao.ReservaDAO;
import app.hotel.gestion.model.Reserva;
import app.hotel.gestion.util.TransactionManager;
import java.sql.Connection;

public class ReservaService {
    private ReservaDAO reservaDAO = new ReservaDAO();

    // Metodo para registrar una nueva reserva asegurandonos que no se producen dos reservas iguales a la vez
    // El nivel de aislamiento es SERIALIZABLE esto provoca que si dos recepcionistas intentan reservar la misma
    // habitación simultáneamente solo uno lo conseguirá
    public boolean registrarNuevaReserva(Reserva reserva) {
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_SERIALIZABLE, conn -> {
                        // Recomprobamos dentro de la propia transaccion si la habitacion sigue libre
                        boolean sigueLibre = reservaDAO.habitacionDisponibleTransaccion(
                                conn, reserva.idHabitacion(), reserva.fechaInicio(), reserva.fechaFin()
                        );

                        // Si se nos adelantaron abortamos la transaccion
                        if (!sigueLibre) {
                            return false;
                        }

                        // Si llegamos aqui es porque la habitacion esta realmente libre e insertamos la reserva
                        return reservaDAO.insertarReserva(conn, reserva);
                    });
        } catch (Exception e) {
            // Si llegamos aqui, el TRANSACTION_MANAGER ya hace un rollback porque hubo algun error
            System.err.println("Error en la transacción de Nueva Reserva: " + e.getMessage());
            return false;
        }
    }
}