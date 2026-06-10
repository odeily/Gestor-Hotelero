package app.hotel.gestion.service;

import app.hotel.gestion.dao.OfertaDAO;
import app.hotel.gestion.model.Oferta;
import app.hotel.gestion.model.OfertaHistorial;
import app.hotel.gestion.util.TransactionManager;

import java.sql.Connection;
import java.util.List;

// Contiene la logica para gestionar ofertas
public class OfertaService {
    // Instancia del DAO para acceder a ofertas en BD
    private final OfertaDAO ofertaDAO = new OfertaDAO();

    public static final class ResultadoLanzamientoOferta {
        private final Integer idOferta;
        private final Integer totalEnviados;
        private final String error;

        private ResultadoLanzamientoOferta(Integer idOferta, Integer totalEnviados, String error) {
            this.idOferta = idOferta;
            this.totalEnviados = totalEnviados;
            this.error = error;
        }

        public static ResultadoLanzamientoOferta exito(Integer idOferta, Integer totalEnviados) {
            return new ResultadoLanzamientoOferta(idOferta, totalEnviados, null);
        }

        public static ResultadoLanzamientoOferta error(String mensajeError) {
            return new ResultadoLanzamientoOferta(null, null, mensajeError);
        }

        public Integer getIdOferta() {
            return idOferta;
        }

        public Integer getTotalEnviados() {
            return totalEnviados;
        }

        public String getError() {
            return error;
        }

        public boolean hayError() {
            return error != null;
        }
    }

    // Obtiene todas las gamas de habitaciones disponibles
    public List<String> obtenerGamasHabitacion() {
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> ofertaDAO.obtenerGamasHabitacionDisponibles(conn));
        } catch (Exception e) {
            return List.of();
        }
    }

    // Obtiene historial de ofertas enviadas a un cliente
    public List<OfertaHistorial> obtenerHistorialOfertas(String dniCliente) {
        // Si no hay DNI, devuelve lista vacia
        if (dniCliente == null || dniCliente.trim().isEmpty()) {
            return List.of();
        }
        try {
            return TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> ofertaDAO.obtenerHistorialOfertas(conn, dniCliente.trim()));
        } catch (Exception e) {
            return List.of();
        }
    }

    // Procesa lanzamiento de oferta a todos los clientes de una gama
    public ResultadoLanzamientoOferta procesarLanzamientoOferta(String descripcion, String gamaHabitacion, String precioTotalStr, String dniRecepcionista) {
        // Valida datos obligatorios
        if (descripcion == null || descripcion.trim().isEmpty()) {
            return ResultadoLanzamientoOferta.error("La descripción de la oferta es obligatoria.");
        }

        if (gamaHabitacion == null || gamaHabitacion.trim().isEmpty()) {
            return ResultadoLanzamientoOferta.error("Debes seleccionar una gama de habitación.");
        }

        if (dniRecepcionista == null || dniRecepcionista.trim().isEmpty()) {
            return ResultadoLanzamientoOferta.error("No se pudo identificar al recepcionista.");
        }

        // Parsea precio y calcula comision
        Double precioTotal = parsearDecimal(precioTotalStr);
        if (precioTotal == null) {
            return ResultadoLanzamientoOferta.error("El precio total debe ser un número válido (ej. 199.99).");
        }
        if (precioTotal <= 0) {
            return ResultadoLanzamientoOferta.error("El precio total debe ser mayor que 0.");
        }

        double comision = Math.round(precioTotal * 0.10 * 100.0) / 100.0;

        // Crea el objeto Oferta y lanza en SQL
        Oferta oferta = new Oferta(0, comision, precioTotal, gamaHabitacion.trim(), descripcion.trim());

        try {
            OfertaDAO.RegistroOferta registro = TransactionManager.executeTransaction(Connection.TRANSACTION_READ_COMMITTED, conn -> ofertaDAO.registrarOferta(conn, oferta, dniRecepcionista.trim()));
            if (registro == null) {
                return ResultadoLanzamientoOferta.error("No se pudo registrar la oferta en la base de datos.");
            }
            return ResultadoLanzamientoOferta.exito(registro.idOferta(), registro.totalEnviados());
        } catch (Exception e) {
            return ResultadoLanzamientoOferta.error("No se pudo registrar la oferta en la base de datos.");
        }
    }

    private Double parsearDecimal(String valor) {
        // Normaliza coma o punto y parsea
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }

        String normalizado = valor.trim().replace(',', '.');
        try {
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
