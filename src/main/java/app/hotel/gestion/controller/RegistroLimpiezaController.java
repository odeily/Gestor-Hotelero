package app.hotel.gestion.controller;

import app.hotel.gestion.model.Habitacion;
import app.hotel.gestion.model.Instalacion;
import app.hotel.gestion.service.HabitacionService;
import app.hotel.gestion.service.InstalacionService;
import app.hotel.gestion.service.LimpiadorService;
import app.hotel.gestion.util.RutasVistas;
import app.hotel.gestion.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RegistroLimpiezaController extends BaseController  {

    //Campos FXML
    @FXML private Label lblFechaActual; // Etiqueta que muestra la fecha actual
    @FXML private FlowPane panelZonas;  // Panel donde se cargan las habitaciones/instalaciones con CheckBox
    @FXML private Button btnFinalizarRegistro;  // Boton para finalizar el registro de limpieza

    // Servicios para acceder a los datos de habitaciones, instalaciones y limpiadores
    private final HabitacionService habitacionService = new HabitacionService();
    private final InstalacionService instalacionService = new InstalacionService();
    private final LimpiadorService limpiadorService = new LimpiadorService();

    private String tipoLimpieza;    // Variable para almacenar el tipo de limpieza (HABITACION o INSTALACION) que se va a registrar

    // Inicializacion del controlador, se establece la fecha actual en la etiqueta y se cargan las zonas correspondientes al tipo de limpieza
    // Se ejecuta automaticamente al cargar la vista
    @FXML
    public void initialize() {
        lblFechaActual.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
        // Si el tipo de limpieza no se ha establecido previamente, se asigna el valor por defecto "HABITACION"
        if (tipoLimpieza == null) {
            tipoLimpieza = "HABITACION";
        }

        cargarZonas();  // Carga las habitaciones o instalaciones en el panel dependiendo del tipo de limpieza
    }

    // Metodo para inicializar los datos del controlador, se llama desde la vista que navega a esta pantalla y se le pasa el tipo de limpieza a registrar
    // Se consigue que el mismo controlador pueda ser reutilizado para registrar tanto limpiezas de habitaciones como de instalaciones, dependiendo del valor que se le pase en este metodo
    public void initData(String tipoLimpieza) {
        this.tipoLimpieza = (tipoLimpieza == null || tipoLimpieza.isBlank()) ? "HABITACION" : tipoLimpieza;
        if (panelZonas != null) {
            cargarZonas();
        }
    }

    // Metodo para cargar las habitaciones/instalaciones en el panel dependiendo del tipo de limpieza
    private void cargarZonas() {
        // Primeramente se limpia el UI, el panel, para evitar que se acumulen CheckBox duplicados al recargar las zonas
        panelZonas.getChildren().clear();

        if ("HABITACION".equals(tipoLimpieza)) {
            // Obtener el listado de todas las habitaciones asi como aquellas que ya hayan sido limpiadas en el dia de hoy (para desactiarlas en Checkboxs)
            List<Habitacion> habitaciones = habitacionService.obtenerListadoHabitaciones();
            List<Integer> limpiadasHoy = limpiadorService.obtenerHabitacionesLimpiadasHoy();
            
            for (Habitacion hab : habitaciones) {
                // Para cada habitacion se crea un CheckBox con su numero de puerta, se guarda el numero de puerta en el userData del CheckBox para luego identificarlo
                // y se le da estilo CSS
                CheckBox cb = new CheckBox("Habitación " + hab.numPuerta());
                cb.setUserData(hab.numPuerta());
                cb.getStyleClass().add("zona-checkbox");

                // Si la habitacion ya fue limpiada hoy, se desactiva el CheckBox y se agrega un mensaje informativo
                if (limpiadasHoy.contains(hab.numPuerta())) {
                    cb.setDisable(true);
                    cb.setText(cb.getText() + " (Limpiada)");
                }
                
                panelZonas.getChildren().add(cb);   // Se agrega el CheckBox al panel
            }

        } else if ("INSTALACION".equals(tipoLimpieza)) {
            // Si la limpieza fuese de instalaciones, se realiza exactamente el mismo proceso
            List<Instalacion> instalaciones = instalacionService.obtenerTodasLasInstalaciones();
            List<Integer> limpiadasHoy = limpiadorService.obtenerInstalacionesLimpiadasHoy();
            
            for (Instalacion inst : instalaciones) {
                CheckBox cb = new CheckBox(inst.nombre());
                cb.setUserData(inst.idInstalacion());
                cb.getStyleClass().add("zona-checkbox");
                
                if (limpiadasHoy.contains(inst.idInstalacion())) {
                    cb.setDisable(true);
                    cb.setText(cb.getText() + " (Limpiada)");
                }
                
                panelZonas.getChildren().add(cb);
            }
        }
    }

    // Metodo para manejar la finalizacion del registro de limpieza, se ejecuta cuando se presiona el boton de "Finalizar Registro"
    @FXML
    private void handleFinalizarRegistro(ActionEvent event) {
        // Primero se obtiene el DNI del limpiador desde la sesion, comprobando su validez
        String dniLimpiador = SessionManager.getDni();
        if (dniLimpiador == null) {
            alerta(Alert.AlertType.ERROR, "Error", "No hay sesión activa", "No se pudo obtener el DNI del limpiador.");
            return;
        }

        // Recorrer los CheckBox del paner para obtener los IDs de las zonas seleccionadas (habitaciones o instalaciones), utilizando el userData para identificar cada zona
        List<Integer> seleccionados = new ArrayList<>();
        for (Node node : panelZonas.getChildren()) {
            if (node instanceof CheckBox) {
                CheckBox cb = (CheckBox) node;
                if (cb.isSelected() && cb.getUserData() != null) {  // Si el CheckBox esta seleccionado y tiene un userData valido, se añade a la lista de seleccionados
                    seleccionados.add((Integer) cb.getUserData());
                }
            }
        }

        // Si no se ha seleccionado ninguna zona, se muestra una alerta y se detiene el proceso
        if (seleccionados.isEmpty()) {
            alerta(Alert.AlertType.WARNING, "Sin selección", "No has seleccionado ninguna zona", "Selecciona al menos una zona para registrar su limpieza.");
            return;
        }

        // Llamar al servicio para registrar la limpieza, se pasa el tipo de limpieza de manera que el servicio se encarga de distinguir si se trata de habitaciones o instalaciones
        boolean exito = limpiadorService.registrarLimpieza(tipoLimpieza, dniLimpiador, seleccionados);

        // Imprimir el resultado obtenido tras el registro, informando al usuario si tuvo exito o si hubo un error
        if (exito) {
            alerta(Alert.AlertType.INFORMATION, "Éxito", "Limpieza registrada", "Se han guardado correctamente los registros de limpieza.");
            navegar(RutasVistas.DASHBOARD_LIMPIADOR, "Mantenimiento y Limpieza");   // Si se tiene exito, volver al dashboard del limpiador
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "Fallo al registrar", "Ha ocurrido un error en la base de datos.");
        }
    }

    // Metodo para manejar el boton de volver, solamente se navega de vuelta al dashboard del limpiador
    @FXML
    private void handleVolver(ActionEvent event) {
        navegar(RutasVistas.DASHBOARD_LIMPIADOR, "Mantenimiento y Limpieza");
    }
}
