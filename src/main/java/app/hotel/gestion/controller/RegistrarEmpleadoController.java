package app.hotel.gestion.controller;

import app.hotel.gestion.util.RutasVistas;
import app.hotel.gestion.service.EmpleadoService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

// Registro de nuevos empleados en el sistema
public class RegistrarEmpleadoController extends BaseController  {

    @FXML private TextField txtDni;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellidos;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtDireccion;
    @FXML private TextField txtFechaNacimiento;
    @FXML private ComboBox<String> cbTipoEmpleado;
    @FXML private ComboBox<String> cbPermisos;
    @FXML private TextField txtSalario;
    @FXML private TextField txtFechaContratacion;
    @FXML private Button btnRegistrar;
    @FXML private Button btnVolver;

    private final EmpleadoService empleadoService = new EmpleadoService();

    // Inicializa las opciones de los desplegables
    @FXML
    public void initialize() {
        cbTipoEmpleado.getItems().addAll("RECEPCIONISTA", "LIMPIADOR", "ANIMADOR");
        cbPermisos.getItems().addAll("USUARIO", "ADMIN");
        cbPermisos.setValue("USUARIO"); // Valor por defecto
    }

    // Registro de un nuevo empleado
    @FXML
    public void handleRegistrar(ActionEvent event) {
        // Recopila datos introducidos en la interfaz
        String dni = txtDni.getText();
        String nombre = txtNombre.getText();
        String apellidos = txtApellidos.getText();
        String telefono = txtTelefono.getText();
        String correo = txtCorreo.getText();
        String direccion = txtDireccion.getText();
        String fechaNacimiento = txtFechaNacimiento.getText();
        String tipoEmpleado = cbTipoEmpleado.getValue();
        String permisos = cbPermisos.getValue();
        String salario = txtSalario.getText();
        String fechaContratacion = txtFechaContratacion.getText();

        // Envia los datos al servicio para validacion y procesamiento
        String errorValidacion = empleadoService.procesarRegistroEmpleado(dni, nombre, apellidos, telefono, correo, direccion, fechaNacimiento, tipoEmpleado, permisos, salario, fechaContratacion);

        // Actua en base a la respuesta del servicio
        if (errorValidacion == null) {
            alerta(Alert.AlertType.INFORMATION, "Registro Exitoso", "¡Empleado registrado!", "El empleado se ha guardado correctamente.");
            limpiarFormulario();
        } else {
            alerta(Alert.AlertType.ERROR, "Error de Validación", "Datos incorrectos", errorValidacion);
        }
    }

    // Limpia todos los campos del formulario despues del registro
    private void limpiarFormulario() {
        txtDni.clear();
        txtNombre.clear();
        txtApellidos.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtDireccion.clear();
        txtFechaNacimiento.clear();
        cbTipoEmpleado.setValue(null);
        cbPermisos.setValue("USUARIO");
        txtSalario.clear();
        txtFechaContratacion.clear();
    }

    // Vuelve al dashboard principal
    @FXML
    public void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_RECEPCIONISTA, "Dashboard");
    }
}
