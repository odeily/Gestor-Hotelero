package app.hotel.gestion.controller;

import app.hotel.gestion.service.FichajeService;
import app.hotel.gestion.util.RutasVistas;
import app.hotel.gestion.util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;
// Clase que maneja la ventana principal de los limpiadores
public class LimpiadorDashboardController extends BaseController  {

    @FXML private VBox panelJefe;
    private final FichajeService fichajeService = new FichajeService();

    @FXML
    // Metodo que inicializa el controlador
    public void initialize() {
        if (!SessionManager.isAdmin()) {
            panelJefe.setVisible(false);
            panelJefe.setManaged(false);
        }
    }

    @FXML
    // Metodo que permite registrar la salida del trabajo del limpiador, la entrada se registra automaticamente
    private void handleFicharSalida(ActionEvent event) {
        // Lee rol y dni y mira si hay un turno abierto para decidir entrada o salida
        String rol = SessionManager.getRol();
        String dni = SessionManager.getDni();

        //Se obtiene un booleano indicando si el animador tiene algun fichaje abierto
        boolean abierto = fichajeService.tieneFichajeAbierto(rol, dni);

        if (abierto) {
            // Intentamos registrar la salida
            boolean salidaRegistrada = fichajeService.registrarSalida(rol, dni);
            if (!salidaRegistrada) {
                alerta(
                        Alert.AlertType.ERROR,
                        "Error al fichar salida",
                        "No se pudo registrar la salida",
                        "Inténtalo de nuevo o contacta con administración."
                );
                return;
            }

            alerta(
                    Alert.AlertType.INFORMATION,
                    "Salida registrada",
                    "Fichaje completado",
                    "La salida se ha registrado correctamente."
            );

            // Cerramos sesion al salir
            SessionManager.endSession();
            navegar(RutasVistas.LOGIN, "Gestión Hotelera - Login");
            return;
        }

        // Si no hay turno abierto, registramos entrada
        boolean entradaRegistrada = fichajeService.registrarEntradaEnLogin(rol, dni);
        if (!entradaRegistrada) {
            alerta(
                    Alert.AlertType.ERROR,
                    "Error al fichar entrada",
                    "No se pudo registrar la entrada",
                    "Inténtalo de nuevo o contacta con administración."
            );
            return;
        }

        alerta(
                Alert.AlertType.INFORMATION,
                "Entrada registrada",
                "Fichaje completado",
                "La entrada se ha registrado correctamente."
        );
    }

    @FXML
    // Metodo que maneja el boton de registrar limpieza de habitaciones
    private void handleRegistrarLimpiezaHabitaciones(ActionEvent event) {
        navegar(RutasVistas.REGISTRO_LIMPIEZA, "Registrar Limpieza Habitaciones", "HABITACION");
    }

    @FXML
    // Metodo que maneja el boton de registrar limpieza de instalaciones
    private void handleRegistrarLimpiezaInstalaciones(ActionEvent event) {
        navegar(RutasVistas.REGISTRO_LIMPIEZA, "Registrar Limpieza Instalaciones", "INSTALACION");
    }

    @FXML
    // Metodo que maneja el boton de ver instalaciones
    private void handleVerInstalaciones(ActionEvent event) {
        navegar(RutasVistas.VER_INSTALACIONES, "Ver Instalaciones");
    }

    @FXML
    // Metodo que maneja el boton de gestionar limpiadores
    private void handleGestionarLimpiadores(ActionEvent event) {
        navegar(RutasVistas.GESTIONAR_LIMPIADORES, "Gestionar Limpiadores");
    }

    @FXML
    // Metodo que maneja el boton de carga de trabajo de limpiadores
    private void handleCargaTrabajo(ActionEvent event) {
        navegar(RutasVistas.CARGA_TRABAJO_LIMPIADORES, "Carga de Trabajo Limpiadores");
    }

    @FXML
    // Metodo que maneja el boton de cambiar contraseña
    private void handleCambiarContrasena(ActionEvent event) {
        navegar(RutasVistas.CAMBIAR_CONTRASENA, "Cambiar Contraseña");
    }
}
