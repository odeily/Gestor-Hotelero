package app.hotel.gestion.controller;

import app.hotel.gestion.util.RutasVistas;
import app.hotel.gestion.service.ClienteService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Alert;

public class RegistrarClienteController extends BaseController  {

    @FXML private TextField txtTelefono;
    @FXML private Button btnRegistrar;
    @FXML private RadioButton rbHombre;
    @FXML private RadioButton rbMujer;
    @FXML private ToggleGroup tgSexo;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtDni;
    @FXML private TextField txtFechaNacimiento;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPais;
    private final ClienteService clienteService = new ClienteService();

    // Manejador para realizar el registro una vez accionado el boton
    @FXML
    public void handleRegistrar(ActionEvent event) {
        // Recoger datos directamente de la interfaz
        String dni = txtDni.getText();
        String nombre = txtNombre.getText();
        String apellidos = txtApellidos.getText();
        String correo = txtCorreo.getText();
        String telefono = txtTelefono.getText();
        String direccion = txtDireccion.getText();
        String fechaNacimientoStr = txtFechaNacimiento.getText();
        String pais = txtPais.getText();
        RadioButton selectedSexo = (RadioButton) tgSexo.getSelectedToggle();
        String sexoUI = (selectedSexo != null) ? selectedSexo.getText() : "";

        // Enviar a la Capa de Servicio para validarlos y procesarlos y recibir una respuesta
        String errorValidacion = clienteService.procesarRegistroCliente(
                dni, nombre, apellidos, correo, telefono, direccion, fechaNacimientoStr, pais, sexoUI
        );

        // Actuar según la respuesta del Servicio
        if (errorValidacion == null) {
            // Si el servicio devuelve null
            alerta(Alert.AlertType.INFORMATION, "Registro Exitoso", "¡Cliente registrado!",
                    "El cliente se ha guardado correctamente.");
            limpiarFormulario();
        } else alerta(Alert.AlertType.ERROR, "Error de Validación", "Datos incorrectos", errorValidacion);
    }

    // Metodo para limpiar todos los campos de la interfaz de registro
    private void limpiarFormulario() {
        txtDni.clear();
        txtNombre.clear();
        txtApellidos.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        txtDireccion.clear();
        txtFechaNacimiento.clear();
        txtPais.clear();
        tgSexo.selectToggle(null);
    }

    // Manejador para volver al panel del recepcionista una vez terminado el registro
    @FXML
    public void handleVolver(){
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Registrar Nuevo Cliente");
    }
}