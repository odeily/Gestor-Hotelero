package app.hotel.gestion.service;

import app.hotel.gestion.dao.AnhadirCargoExtraDAO;
import app.hotel.gestion.model.Reserva;
import app.hotel.gestion.model.Servicio;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.util.List;

// Servicio dedicado a gestionar la transaccion de registrar un cargo extra a una reserva activa
public class AnhadirCargoExtraService {

    private final AnhadirCargoExtraDAO anhadirCargoExtraDAO = new AnhadirCargoExtraDAO();   //Instancia del DAO para acceder a la base de datos

    // Metodo para obtener la lista de servicios disponibles para cargar a una reserva
    // Se utiliza en la vista para mostrar al recepcionista aquellos servicios disponibles en el momento actual
    public List<Servicio> obtenerServiciosDisponibles() {
       // Ejecutar la consulta con READ_COMITTED, pues solamente se realiza una consulta de lectura
        try {
            return TransactionManager.executeTransaction(
                    Connection.TRANSACTION_READ_COMMITTED,
                    conn -> anhadirCargoExtraDAO.obtenerServiciosDisponibles(conn)
            );
        } catch (Exception e) {
            return List.of();
        }
    }

    // Metodo que orquesta todo el proceso de ejecucion de la transaccion para registrar un cargo extra a una reserva activa
    public void registrarCargoExtra(String numHabitacionStr, String idServicioStr) throws Exception {
        // Convertir el numero de habitacion y el ID del servicio a enteros positivos (al pasarlos como texto desde la vista, es necesario validarlos y convertirlos antes de usarlos en la transaccion)
        // Si no fuesen enteros positivos, se devuelve un mensaje de error
        Integer numHabitacion = parsearEnteroPositivo(numHabitacionStr);
        if (numHabitacion == null) {
            throw new Exception("El número de habitación debe ser un entero positivo.");
        }

        Integer idServicio = parsearEnteroPositivo(idServicioStr);
        if (idServicio == null) {
            throw new Exception("El ID del servicio debe ser un entero positivo.");
        }

        // Ejecutar la transaccion con SERIALIZABLE, pues se realizan varias consultas y N inserciones que deben ser atomicas y consistentes
        try {
            TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> {
                // 1) Obtener la reserva activa asociada a la habitacion indicada en ese momento
                Reserva reservaActiva = anhadirCargoExtraDAO.obtenerReservaActivaPorHabitacion(conn, numHabitacion);
                if (reservaActiva == null) {
                    throw new Exception("No hay ninguna reserva activa para esa habitación.");
                }

                // 2) Contar el numero de huespedes que se alojan en esa reserva activa, para saber cuantas veces se debe cargar el servicio extra (una por cada huesped)
                int cantidadHuespedes = anhadirCargoExtraDAO.contarHuespedesReserva(conn, reservaActiva.idReserva());
                if (cantidadHuespedes <= 0) {
                    throw new Exception("No se pudo determinar el número de huéspedes de la reserva.");
                }

                // 3) Obtener el servicio a cargar indicado, volviendo a verificar que esta disponible en ese momento
                Servicio servicio = anhadirCargoExtraDAO.obtenerServicioDisponiblePorId(conn, idServicio);
                if (servicio == null) {
                    throw new Exception("El servicio no existe o no está disponible.");
                }

                // 4) Registrar el cargo extra en la base de datos, insertando una fila en CARGOS_EXTRA por cada huesped alojado en la reserva activa
                boolean cargosInsertados = anhadirCargoExtraDAO.insertarCargosExtraPorHuespedes(
                        conn,
                        reservaActiva.idReserva(),
                        servicio.idServicio(),
                        cantidadHuespedes
                );
                if (!cargosInsertados) {
                    throw new Exception("No se pudo registrar el cargo extra en la base de datos.");
                }

                // Si todo ha ido bien, finalizar sin errores
                return null;
            });
        // Si ha habido algun error, se captura la excepcion y se extrae un mensaje de error para devolver a la vista, indicando que no se pudo registrar el cargo extra
        } catch (Exception e) {
            if (e.getMessage() != null && !e.getMessage().isBlank()) {
                throw new Exception(e.getMessage());
            }
            throw new Exception("No se pudo registrar el cargo extra.");
        }
    }

    // Metodo auxiliar para convertir un String a un Integer positivo
    // Devuelve null si el String no representa un entero positivo valido
    private Integer parsearEnteroPositivo(String valor) {
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }

        try {
            int numero = Integer.parseInt(valor.trim());
            return (numero > 0) ? numero : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
