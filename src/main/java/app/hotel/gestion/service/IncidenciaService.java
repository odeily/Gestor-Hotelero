package app.hotel.gestion.service;

import app.hotel.gestion.dao.IncidenciaDAO;
import app.hotel.gestion.dao.ReservaDAO;
import app.hotel.gestion.model.Habitacion;
import app.hotel.gestion.model.Incidencia;
import app.hotel.gestion.util.TransactionManager;


import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

// Contiene la logica de negocio para gestionar incidencias
public class IncidenciaService {

    // Instancias de DAOs que acceden a base de datos
    private final IncidenciaDAO incidenciaDAO = new IncidenciaDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    // Procesa registro de incidencia (valida datos, guarda en BD)
    public String procesarRegistroIncidencia(String fechaIncidenciaStr, String dniCliente, String descripcion) {

        // Valida campos del formulario
        if (fechaIncidenciaStr == null || fechaIncidenciaStr.trim().isEmpty()) {
            return "La fecha de la incidencia es obligatoria.";
        }

        if (dniCliente == null || dniCliente.trim().isEmpty()) {
            return "El DNI del cliente es obligatorio.";
        }

        if (descripcion == null || descripcion.trim().isEmpty()) {
            return "La descripción de la incidencia es obligatoria.";
        }

        // Convierte string a fecha
        LocalDate fechaIncidencia;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            fechaIncidencia = LocalDate.parse(fechaIncidenciaStr.trim(), formatter);
        } catch (DateTimeParseException e) {
            return "La fecha debe tener el formato DD-MM-YYYY (ej. 08-04-2026).";
        }

        // Normaliza DNI y verifica que el cliente existe
        String dniNormalizado = dniCliente.trim();
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> {
                // El cliente debe existir en la BD
                if (!incidenciaDAO.existeCliente(conn, dniNormalizado)) {
                    return "El cliente con DNI " + dniNormalizado + " no existe en el sistema.";
                }

                // Agrega habitacion actual si existe
                String descripcionCompleta = descripcion.trim();
                int habitacionActual = reservaDAO.obtenerHabitacionActualCliente(conn, dniNormalizado);
                if (habitacionActual > 0) {
                    descripcionCompleta += " (Habitación " + habitacionActual + ")";
                }

                // Crea objeto incidencia y guarda
                Incidencia nuevaIncidencia = new Incidencia(0, dniNormalizado, null, fechaIncidencia, descripcionCompleta, 0, 0, null, null);

                // Si el registro fue exitoso devuelve null
                boolean exito = incidenciaDAO.registrarIncidencia(conn, nuevaIncidencia);
                if (exito) {
                    return null;
                } else {
                    return "Error al guardar la incidencia en la base de datos.";
                }
            });
        } catch (Exception e) {
            return "Error al guardar la incidencia en la base de datos.";
        }
    }

    // Obtiene todas las incidencias de clientes con reserva activa
    public List<Incidencia> obtenerClientesConReservaActivaEIncidenciaDuranteReserva() {
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> incidenciaDAO.obtenerClientesConReservaActivaEIncidenciaDuranteReserva(conn));
        } catch (Exception e) {
            return List.of();
        }
    }

    // Obtiene todas las incidencias con informacion de su reserva asociada
    public List<Incidencia> obtenerTodasIncidenciasConEstadoReserva() {
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> incidenciaDAO.obtenerTodasIncidenciasConEstadoReserva(conn));
        } catch (Exception e) {
            return List.of();
        }
    }

    // Actualiza descripcion de una incidencia
    public String actualizarDescripcion(int numero, String dniCliente, String nuevaDescripcion) {
        // Valida parametros basicos
        if (dniCliente == null || dniCliente.trim().isEmpty()) return "DNI de cliente inválido.";
        if (nuevaDescripcion == null || nuevaDescripcion.trim().isEmpty()) return "La descripción no puede estar vacía.";

        try {
            boolean exito = TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> incidenciaDAO.actualizarDescripcion(conn, numero, dniCliente.trim(), nuevaDescripcion.trim()));
            if (exito) {
                return null;
            } else {
                return "No se pudo actualizar la incidencia en la base de datos.";
            }
        } catch (Exception e) {
            return "No se pudo actualizar la incidencia en la base de datos.";
        }
    }

    public String eliminarIncidencia(int numero, String dniCliente) {
        // Borra la incidencia seleccionada
        if (dniCliente == null || dniCliente.trim().isEmpty()) return "DNI de cliente inválido.";

        try {
            boolean exito = TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> incidenciaDAO.eliminarIncidencia(conn, numero, dniCliente.trim()));
            if (exito) {
                return null;
            } else {
                return "No se pudo eliminar la incidencia (puede que ya no exista).";
            }
        } catch (Exception e) {
            return "No se pudo eliminar la incidencia (puede que ya no exista).";
        }
    }

    public int obtenerOcupantesReserva(int idReserva) {
        // Obtiene el numero de huespedes para calcular capacidad
        if (idReserva <= 0) return 0;
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> reservaDAO.contarHuespedesReserva(conn, idReserva));
        } catch (Exception e) {
            return 0;
        }
    }

    public List<Habitacion> obtenerHabitacionesPremiumDisponibles(
            int idReserva,
            LocalDate fechaInicio,
            LocalDate fechaFin,
            int capacidadMin,
            int habitacionExcluir
    ) {
        // Normaliza fechas y capacidad y pasa al DAO
        if (fechaInicio == null) return List.of();
        LocalDate fechaFinNorm;
        if (fechaFin != null) {
            fechaFinNorm = fechaFin;
        } else {
            fechaFinNorm = LocalDate.of(9999, 12, 31);
        }
        int cap = Math.max(1, capacidadMin);
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> reservaDAO.buscarHabitacionesPremiumDisponibles(conn, fechaInicio, fechaFinNorm, idReserva, cap, habitacionExcluir));
        } catch (Exception e) {
            return List.of();
        }
    }

    public String reubicarHabitacion(int idReserva, java.time.LocalDate fechaInicio, java.time.LocalDate fechaFin, String nuevaHabitacionStr) {
        // Valida la entrada antes de llamar al DAO
        if (idReserva <= 0) return "Reserva inválida.";
        if (fechaInicio == null) return "Fechas de reserva inválidas.";
        java.time.LocalDate fechaFinNorm;
        if (fechaFin != null) {
            fechaFinNorm = fechaFin;
        } else {
            fechaFinNorm = java.time.LocalDate.of(9999, 12, 31);
        }
        if (nuevaHabitacionStr == null || nuevaHabitacionStr.trim().isEmpty()) return "Indica un número de habitación.";

        int nuevaHabitacion;
        try {
            nuevaHabitacion = Integer.parseInt(nuevaHabitacionStr.trim());
        } catch (NumberFormatException e) {
            return "La habitación debe ser un número (ej. 203).";
        }

        try {
            boolean exito = TransactionManager.executeTransaction(Connection.TRANSACTION_SERIALIZABLE, conn -> reservaDAO.actualizarHabitacionReserva(conn, idReserva, nuevaHabitacion, fechaInicio, fechaFinNorm));
            if (exito) {
                return null;
            } else {
                return "No se pudo actualizar la habitación de la reserva.";
            }
        } catch (Exception e) {
            return "No se pudo actualizar la habitación de la reserva.";
        }
    }
}
