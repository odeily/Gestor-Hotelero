package app.hotel.gestion.controller;

import app.hotel.gestion.service.IncidenciaService;
import app.hotel.gestion.util.RutasVistas;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

// Registra nuevas incidencias reportadas por clientes
public class RegistrarIncidenciaController extends BaseController  {

    @FXML private TextField txtFechaIncidencia;
    @FXML private TextField txtDniCliente;
    @FXML private TextArea txtDescripcion;
    @FXML private Button btnRegistrar;
    @FXML private Button btnAtras;

    private final IncidenciaService incidenciaService = new IncidenciaService();

    @FXML
    public void handleRegistrar(ActionEvent event) {
        // Recopila datos del formulario
        String fechaIncidencia = txtFechaIncidencia.getText();
        String dniCliente = txtDniCliente.getText();
        String descripcion = txtDescripcion.getText();

        // Envia a servicio para validar y registrar
        String errorValidacion = incidenciaService.procesarRegistroIncidencia(fechaIncidencia, dniCliente, descripcion);

        // Actua segun resultado
        if (errorValidacion == null) {
            // Muestra confirmacion y limpia
            alerta(Alert.AlertType.INFORMATION, "Registro Exitoso", "¡Incidencia registrada!", "La incidencia se ha guardado correctamente en la base de datos.");
            limpiarFormulario();
        } else {
            // Muestra mensaje de error
            alerta(Alert.AlertType.ERROR, "Error de Validación", "Datos incorrectos", errorValidacion);
        }
    }

    @FXML
    void handleAtras(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Vista Recepcionista");
    }

    private void limpiarFormulario() {
        txtFechaIncidencia.clear();
        txtDniCliente.clear();
        txtDescripcion.clear();
    }
}
