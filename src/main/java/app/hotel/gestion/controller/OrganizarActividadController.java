package app.hotel.gestion.controller;

import app.hotel.gestion.service.InstalacionService;
import app.hotel.gestion.service.ActividadService;
import app.hotel.gestion.model.Instalacion;
import app.hotel.gestion.model.Actividad;
import app.hotel.gestion.util.RutasVistas;
import app.hotel.gestion.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.time.LocalDate;
// Clase dedicada a manejar la ventana de organizar actividad
public class OrganizarActividadController extends BaseController  {

    @FXML private TextField txtTitulo;
    @FXML private DatePicker dpFecha;
    @FXML private TextField txtHora;
    @FXML private ComboBox<String> cbInstalacion;
    @FXML private TextArea txtDescripcion;
    @FXML private Button btnRegistrar;
    @FXML private Button btnVolver;

    private InstalacionService instalacionService;
    private ActividadService actividadService;

    @FXML
    // Metodo de inicializacion del controlador
    public void initialize() {
        instalacionService = new InstalacionService();
        actividadService = new ActividadService();
        cargarInstalaciones();
    }

    // Metodo que obtiene el listado de instalaciones y las carga en el desplegable
    private void cargarInstalaciones() {
        // Cargamos el listado completo de instalaciones en el combobox
        List<Instalacion> instalaciones = instalacionService.obtenerTodasLasInstalaciones();
        for (Instalacion instalacion : instalaciones) {
            String displayText = instalacion.idInstalacion() + " | " + instalacion.nombre();
            cbInstalacion.getItems().add(displayText);
        }
    }

    // Metodo que extrae la id de la instalacion del desplegable
    private Integer extraerIdInstalacion() {
        // Metodo para obtener el id de la instalacion seleccionada
        String selected = cbInstalacion.getValue();
        if (selected != null && !selected.isEmpty()) {
            try {
                String idPart = selected.split("\\|")[0].trim();
                return Integer.parseInt(idPart);
            } catch (NumberFormatException e) {
                System.err.println("Error al parsear ID de instalación: " + e.getMessage());
                return null;
            }
        }
        return null;
    }

    @FXML
    // Metodo que gestiona el boton
    private void handleRegistrar(ActionEvent event) {
        String titulo = txtTitulo.getText().trim();
        LocalDate date = dpFecha.getValue();
        String horaStr = txtHora.getText().trim();
        Integer idInstalacion = extraerIdInstalacion();
        String descripcion = txtDescripcion.getText().trim();

        // Comprobaciones previas para que el usuario meta los capos necesarios
        if (titulo.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Campo Vacío", 
                "Error", "El título de la actividad es obligatorio");
            return;
        }

        if (date == null) {
            alerta(Alert.AlertType.WARNING, "Fecha Vacía", 
                "Error", "Debe seleccionar una fecha para la actividad");
            return;
        }

        if (horaStr.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Hora Vacía", 
                "Error", "Debe indicar la hora de la actividad (HH:mm)");
            return;
        }

        if (idInstalacion == null) {
            alerta(Alert.AlertType.WARNING, "Instalación No Seleccionada", 
                "Error", "Debe seleccionar una instalación válida");
            return;
        }

        if (descripcion.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Campo Vacío", 
                "Error", "La descripción de la actividad es obligatoria");
            return;
        }

        LocalDateTime fecha = parsearFechaHora(date, horaStr);
        if (fecha == null) {
            alerta(Alert.AlertType.WARNING, "Formato Incorrecto", 
                "Error", "Formato de hora incorrecto. Use HH:mm (ej: 18:30)");
            return;
        }
        // Obtenemos el dni del animador que esta con la sesion iniciada
        String dniAnimador = SessionManager.getDni();
        // Creamos la actividad
        Actividad actividad = new Actividad(titulo, idInstalacion, "", 0, dniAnimador, fecha, descripcion);
        // Mensaje en funcion de si la actividad se registro correctamente
        if (actividadService.registrarActividad(actividad)) {
            alerta(Alert.AlertType.INFORMATION, "Éxito", 
                "Actividad Registrada", "La actividad se ha registrado correctamente");
            navegar(RutasVistas.DASHBOARD_ANIMADOR, "Animación y Eventos");
        } else {
            alerta(Alert.AlertType.ERROR, "Error en Base de Datos", 
                "Error", "No se pudo registrar la actividad. Intente de nuevo");
        }
    }
    // Metodo para pasa a formato LocalDateTime la fecha insertada
    private LocalDateTime parsearFechaHora(LocalDate date, String horaStr) {
        try {
            LocalTime time = LocalTime.parse(horaStr, DateTimeFormatter.ofPattern("HH:mm"));
            return LocalDateTime.of(date, time);
        } catch (Exception e) {
            System.err.println("Error al parsear hora: " + e.getMessage());
            return null;
        }
    }

    @FXML
    // Metodo que maneja el boton de volver
    private void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_ANIMADOR, "Animación y Eventos");
    }
}