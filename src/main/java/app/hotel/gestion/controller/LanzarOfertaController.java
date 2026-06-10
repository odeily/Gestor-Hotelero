package app.hotel.gestion.controller;

import app.hotel.gestion.service.OfertaService;
import app.hotel.gestion.service.OfertaService.ResultadoLanzamientoOferta;
import app.hotel.gestion.util.RutasVistas;
import app.hotel.gestion.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.List;

// Crea y lanza nuevas ofertas especiales a clientes
public class LanzarOfertaController extends BaseController  {

    @FXML private TextArea txtDescripcionOferta;
    @FXML private ComboBox<String> cbGamaHabitacion;
    @FXML private TextField txtPrecioTotal;
    @FXML private TextField txtComision;
    @FXML private Button btnEnviar;
    @FXML private Button btnAtras;

    private final OfertaService ofertaService = new OfertaService();
    private static final double COMISION_PORCENTAJE = 0.10;

    @FXML
    public void initialize() {
        // Carga gamas y bloquea comision porque se calcula automaticamente
        cargarGamasHabitacion();
        txtComision.setEditable(false);
        txtComision.setFocusTraversable(false);
        txtComision.setText("0.00");
        txtPrecioTotal.textProperty().addListener((obs, oldValue, newValue) -> actualizarComisionDesdePrecio(newValue));
    }

    private void cargarGamasHabitacion() {
        // Trae gamas de la base de datos
        List<String> gamas = ofertaService.obtenerGamasHabitacion();
        cbGamaHabitacion.getItems().clear();
        if (gamas.isEmpty()) {
            cbGamaHabitacion.getItems().addAll("Estándar", "Individual", "Superior", "Gran Suite", "Suite Familiar", "PREMIUM");
        } else {
            cbGamaHabitacion.getItems().addAll(gamas);
        }
    }

    @FXML
    private void handleEnviar(ActionEvent event) {
        // Procesa y envia oferta a todos los clientes de esa gama
        ResultadoLanzamientoOferta resultado = ofertaService.procesarLanzamientoOferta(txtDescripcionOferta.getText(), cbGamaHabitacion.getValue(), txtPrecioTotal.getText(), SessionManager.getDni());

        if (resultado.hayError()) {
            // Muestra error si no se pudo procesar
            alerta(Alert.AlertType.ERROR, "Error de Validación", "No se pudo lanzar la oferta", resultado.getError());
            return;
        }

        // Confirma exito
        alerta(Alert.AlertType.INFORMATION, "Oferta lanzada", "Registro completado", "La oferta se ha publicado correctamente con ID: " + resultado.getIdOferta() + "\nClientes notificados: " + resultado.getTotalEnviados());
        limpiarFormulario();
    }

    @FXML
    private void handleAtras(ActionEvent event) {
        // Vuelve sin cambios
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Recepción");
    }

    private void limpiarFormulario() {
        // Limpia campos para el siguiente envio
        txtDescripcionOferta.clear();
        cbGamaHabitacion.getSelectionModel().clearSelection();
        txtPrecioTotal.clear();
        txtComision.setText("0.00");
    }

    private void actualizarComisionDesdePrecio(String precioStr) {
        // Calcula la comision segun el precio
        Double precio = parsearDecimal(precioStr);
        // Si el precio es invalido o negativo, muestra 0.00
        if (precio == null || precio < 0) {
            txtComision.setText("0.00");
            return;
        }

        // Aplica porcentaje de comision (10%) y redondea a 2 decimales
        double comision = Math.round(precio * COMISION_PORCENTAJE * 100.0) / 100.0;
        txtComision.setText(String.format(java.util.Locale.US, "%.2f", comision));
    }

    private Double parsearDecimal(String valor) {
        // Acepta coma o punto y valida
        if (valor == null || valor.trim().isEmpty()) {
            return null;
        }

        // Convierte coma a punto para poder parsear a Double
        String normalizado = valor.trim().replace(',', '.');
        try {
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            // Si no es numero valido, devuelve null
            return null;
        }
    }
}