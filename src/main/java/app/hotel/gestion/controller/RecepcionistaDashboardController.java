package app.hotel.gestion.controller;

import app.hotel.gestion.service.FichajeService;
import app.hotel.gestion.util.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.layout.VBox;

// Gestiona el panel de control del recepcionista
public class RecepcionistaDashboardController extends BaseController {

    @FXML
    private VBox panelJefe;
    private final FichajeService fichajeService = new FichajeService();

    // Inicializa la vista y oculta el panel de jefe si el usuario no es administrador
    @FXML
    public void initialize() {
        if (!SessionManager.isAdmin()) {
            panelJefe.setVisible(false);
            panelJefe.setManaged(false);
        }
    }

    // Navega a la vista para registrar una nueva incidencia
    @FXML
    private void handleRegistrarIncidencia(ActionEvent event) {
        navegar(RutasVistas.REGISTRAR_INCIDENCIA, "Registrar Incidencia");
    }

    // Navega a la vista para registrar un nuevo cliente
    @FXML
    private void handleRegistrarCliente(ActionEvent event) {
        navegar(RutasVistas.REGISTRAR_CLIENTE, "Registrar Nuevo Cliente");
    }

    // Navega a la vista para lanzar una oferta
    @FXML
    private void handleLanzarOferta(ActionEvent event) {
        navegar(RutasVistas.LANZAR_OFERTA, "Lanzar Oferta");
    }

    // Navega a la vista para tramitar el checkout
    @FXML
    private void handleTramitarCheckout(ActionEvent event) {
        navegar(RutasVistas.TRAMITAR_CHECKOUT, "Tramitar Checkout");
    }

    // Gestiona el fichaje de entrada o salida del empleado
    @FXML
    private void handleFicharSalida(ActionEvent event) {
        // Lee el rol y dni para comprobar si hay un turno abierto
        String rol = SessionManager.getRol();
        String dni = SessionManager.getDni();
        boolean abierto = fichajeService.tieneFichajeAbierto(rol, dni);

        if (abierto) {
            // Intenta registrar la salida del empleado
            boolean salidaRegistrada = fichajeService.registrarSalida(rol, dni);
            if (!salidaRegistrada) {
                alerta(Alert.AlertType.ERROR, "Error al fichar salida", "No se pudo registrar la salida", "Inténtalo de nuevo o contacta con administración.");
                return;
            }

            alerta(Alert.AlertType.INFORMATION, "Salida registrada", "Fichaje completado", "La salida se ha registrado correctamente.");

            // Cierra la sesion al registrar la salida
            SessionManager.endSession();
            navegar(RutasVistas.LOGIN, "Gestión Hotelera - Login");
            return;
        }

        // Registra la entrada si no hay un turno abierto
        boolean entradaRegistrada = fichajeService.registrarEntradaEnLogin(rol, dni);
        if (!entradaRegistrada) {
            alerta(Alert.AlertType.ERROR, "Error al fichar entrada", "No se pudo registrar la entrada", "Inténtalo de nuevo o contacta con administración.");
            return;
        }

        alerta(Alert.AlertType.INFORMATION, "Entrada registrada", "Fichaje completado", "La entrada se ha registrado correctamente.");
    }

    // Llama al metodo principal para registrar la entrada o salida
    @FXML
    private void handleFichar(ActionEvent event) {
        handleFicharSalida(event);
    }

    // Navega a la vista para crear una nueva reserva
    @FXML
    private void handleNuevaReserva(ActionEvent event) {
        navegar(RutasVistas.CREAR_RESERVA, "Nueva reserva");
    }

    // Navega a la vista de instalaciones
    @FXML
    private void handleVerInstalaciones(ActionEvent event) {
        navegar(RutasVistas.VER_INSTALACIONES, "Instalaciones");
    }

    // Navega a la vista de habitaciones
    @FXML
    private void handleVerHabitaciones(ActionEvent event) {
        navegar(RutasVistas.VER_HABITACIONES, "Habitaciones");
    }

    // Navega a la vista del catalogo de servicios
    @FXML
    private void handleVerServicios(ActionEvent event) {
        navegar(RutasVistas.VER_SERVICIOS, "Catálogo de Servicios");
    }

    // Navega a la vista de clientes registrados
    @FXML
    private void handleVerClientes(ActionEvent event) {
        navegar(RutasVistas.VER_CLIENTES, "Clientes Registrados");
    }

    // Navega a la vista para agregar cargos extra
    @FXML
    private void handleAplicarCargoExtra(ActionEvent event) {
        navegar(RutasVistas.ANHADIR_CARGOS_EXTRA, "Añadir Cargos Extra");
    }

    // Navega a la vista del historial de ofertas
    @FXML
    private void handleHistorialOfertas(ActionEvent event) {
        navegar(RutasVistas.HISTORIAL_OFERTAS, "Historial de Ofertas");
    }

    // Navega a la vista para gestionar incidencias
    @FXML
    private void handleReubicacion(ActionEvent event) {
        navegar(RutasVistas.GESTIONAR_INCIDENCIAS, "Gestionar Incidencias");
    }

    // Navega a la vista para gestionar empleados
    @FXML
    private void handleGestionarEmpleados(ActionEvent event) {
        navegar(RutasVistas.GESTIONAR_EMPLEADOS, "Gestionar Empleados");
    }

    // Navega a la vista para registrar un nuevo empleado
    @FXML
    private void handleRegistrarEmpleados(ActionEvent event) {
        navegar(RutasVistas.REGISTRAR_EMPLEADO, "Registrar Nuevo Empleado");
    }

    // Navega a la vista para consultar actividades
    @FXML
    private void handleConsultaActividades(ActionEvent event) {
        navegar(RutasVistas.CONSULTA_ACTIVIDADES, "Consulta de Actividades");
    }

    // Navega a la vista para cambiar la contrasena
    @FXML
    private void handleCambiarContrasena(ActionEvent event) {
        navegar(RutasVistas.CAMBIAR_CONTRASENA, "Cambiar Contraseña");
    }
}
