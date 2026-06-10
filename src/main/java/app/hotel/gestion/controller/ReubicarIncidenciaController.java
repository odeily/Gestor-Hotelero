package app.hotel.gestion.controller;

import app.hotel.gestion.model.Habitacion;

import app.hotel.gestion.model.Incidencia;
import app.hotel.gestion.service.IncidenciaService;
import app.hotel.gestion.util.RutasVistas;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

// Cambia cliente a habitacion PREMIUM sin costo adicional por incidencia
public class ReubicarIncidenciaController extends BaseController  {

    @FXML private Label lblInfo;

    @FXML private TableView<Habitacion> tablaHabitaciones;
    @FXML private TableColumn<Habitacion, Integer> colPuerta;
    @FXML private TableColumn<Habitacion, Integer> colCapacidad;
    @FXML private TableColumn<Habitacion, String> colGama;
    @FXML private TableColumn<Habitacion, Double> colPrecio;
    @FXML private TableColumn<Habitacion, Integer> colM2;
    @FXML private TableColumn<Habitacion, String> colBalcon;

    @FXML private ComboBox<String> cbGama;
    @FXML private ComboBox<String> cbCapacidad;
    @FXML private ComboBox<String> cbPrecio;
    @FXML private ComboBox<String> cbBalcon;

    private final IncidenciaService incidenciaService = new IncidenciaService();

    private final ObservableList<Habitacion> masterData = FXCollections.observableArrayList();
    private FilteredList<Habitacion> filtered;

    private Incidencia incidencia;
    private int ocupantes;
    private boolean initialized;

    @FXML
    public void initialize() {
        // Configura tabla de habitaciones
        configurarTabla();
        initialized = true;

        if (incidencia != null) {
            cargarDatos();
            configurarFiltros();
        } else {
            Platform.runLater(() -> {
                if (incidencia == null) {
                    alerta(Alert.AlertType.WARNING, "Sin selección", "No hay incidencia seleccionada", "Vuelve a la lista y selecciona una incidencia.");
                    navegar(RutasVistas.GESTIONAR_INCIDENCIAS, "Gestionar Incidencias");
                }
            });
        }
    }

    public void initData(Incidencia incidencia) {
        this.incidencia = incidencia;
        if (initialized && incidencia != null) {
            cargarDatos();
            configurarFiltros();
        }
    }

    private void configurarTabla() {
        // Enlaza columnas con los atributos de Habitacion
        colPuerta.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().numPuerta()));
        colCapacidad.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().capacidad()));
        colGama.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().gama()));
        colPrecio.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().precio()));
        colM2.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(cellData.getValue().metrosCuadrados()));
        colBalcon.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().balcon() ? "Sí" : "No"));
    }

    private void cargarDatos() {
        // Obtiene numero de huespedes y fecha fin de reserva
        ocupantes = Math.max(1, incidenciaService.obtenerOcupantesReserva(incidencia.idReserva()));

        LocalDate fin;
        if (incidencia.fechaFinReserva() != null) {
            fin = incidencia.fechaFinReserva();
        } else {
            fin = LocalDate.of(9999, 12, 31);
        }

        // Trae habitaciones PREMIUM disponibles en ese rango de fechas
        List<Habitacion> libres = incidenciaService.obtenerHabitacionesPremiumDisponibles(incidencia.idReserva(), incidencia.fechaInicioReserva(), fin, ocupantes, incidencia.habitacion());

        masterData.setAll(libres);
        // Aplica filtros de busqueda
        filtered = new FilteredList<>(masterData, r -> true);
        tablaHabitaciones.setItems(filtered);

        // Muestra informacion de la incidencia y reserva
        String finTxt;
        if (incidencia.fechaFinReserva() != null) {
            finTxt = incidencia.fechaFinReserva().toString();
        } else {
            finTxt = "SIN FIN";
        }

        String fechaIncTxt;
        if (incidencia.fecha() != null) {
            fechaIncTxt = incidencia.fecha().toString();
        } else {
            fechaIncTxt = "(sin fecha)";
        }

        lblInfo.setText("Cliente: " + incidencia.nombreCliente() + " (" + incidencia.cliente() + ")\nReserva activa: Hab. " + incidencia.habitacion() + " | " + incidencia.fechaInicioReserva() + " → " + finTxt + "\nIncidencia #" + incidencia.numero() + " " + fechaIncTxt + "\nDescripción: " + incidencia.descripcion() + "\n\nSe muestran habitaciones de gama PREMIUM libres hasta fin de la reserva y con capacidad para " + ocupantes + " huésped(es).");

        if (masterData.isEmpty()) {
            // Avisa si no hay habitaciones PREMIUM disponibles
            alerta(Alert.AlertType.INFORMATION, "Sin habitaciones disponibles", "No hay Premium con capacidad suficiente", "No se encontraron habitaciones PREMIUM libres para esas fechas con capacidad ≥ " + ocupantes + ".\nAñade más habitaciones PREMIUM (migración V4) o modifica las fechas/reservas para probar.");
        }
    }

    private void configurarFiltros() {
        // Se preselecciona "PREMIUM"
        cbGama.setItems(FXCollections.observableArrayList("Cualquiera", "PREMIUM"));
        cbGama.getSelectionModel().select("PREMIUM");

        // Recorre los datos cargados para extraer valores unicos de capacidades y precios. Se utiliza TreeSet para asegurar que queden ordenados automaticamente
        Set<Integer> capacidades = new TreeSet<>();
        Set<Double> precios = new TreeSet<>();
        for (Habitacion h : masterData) {
            capacidades.add(h.capacidad());
            precios.add(h.precio());
        }

        // Construye el listado del combobox de capacidades, anteponiendo la opcion "Cualquiera" a los valores unicos obtenidos
        ObservableList<String> capItems = FXCollections.observableArrayList();
        capItems.add("Cualquiera");
        capacidades.forEach(c -> capItems.add(String.valueOf(c)));
        cbCapacidad.setItems(capItems);
        cbCapacidad.getSelectionModel().selectFirst();

        // Construye el listado del combobox de precios
        ObservableList<String> precioItems = FXCollections.observableArrayList();
        precioItems.add("Cualquiera");
        precios.forEach(p -> precioItems.add(String.format(java.util.Locale.US, "%.2f", p)));
        cbPrecio.setItems(precioItems);
        cbPrecio.getSelectionModel().selectFirst();

        // Inicializa el combobox de balcon y preselecciona "Cualquiera"
        cbBalcon.setItems(FXCollections.observableArrayList("Cualquiera", "Sí", "No"));
        cbBalcon.getSelectionModel().selectFirst();

        // Agrega listeners a las propiedades de los comboboxes para que la tabla se filtre al cambiar cualquier seleccion
        cbGama.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
        cbCapacidad.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
        cbPrecio.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
        cbBalcon.valueProperty().addListener((obs, o, n) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        // Obtiene valores seleccionados en los comboboxes
        final String gama = cbGama.getValue();
        final String cap = cbCapacidad.getValue();
        final String precio = cbPrecio.getValue();
        final String balcon = cbBalcon.getValue();

        // Aplica filtros a la tabla
        filtered.setPredicate(h -> {
            // Si no es "Cualquiera", debe coincidir
            if (gama != null && !"Cualquiera".equalsIgnoreCase(gama)) {
                if (h.gama() == null || !h.gama().equalsIgnoreCase(gama)) return false;
            }

            // Si se selecciona numero, debe ser exacto
            if (cap != null && !"Cualquiera".equalsIgnoreCase(cap)) {
                try {
                    int c = Integer.parseInt(cap);
                    if (h.capacidad() != c) return false;
                } catch (NumberFormatException ignored) {
                }
            }

            // Si se selecciona, comparar con margen de 0.005
            if (precio != null && !"Cualquiera".equalsIgnoreCase(precio)) {
                try {
                    double p = Double.parseDouble(precio);
                    if (Math.abs(h.precio() - p) > 0.005) return false;
                } catch (NumberFormatException ignored) {
                }
            }

            // Si se selecciona si/no, debe coincidir
            if (balcon != null && !"Cualquiera".equalsIgnoreCase(balcon)) {
                if ("Sí".equalsIgnoreCase(balcon) && !h.balcon()) return false;
                if ("No".equalsIgnoreCase(balcon) && h.balcon()) return false;
            }

            // Si pasa todos los filtros, incluir en tabla
            return true;
        });
    }

    @FXML
    void handleAtras(ActionEvent event) {
        // Vuelve sin cambios
        navegar(RutasVistas.GESTIONAR_INCIDENCIAS, "Gestionar Incidencias");
    }

    @FXML
    void handleEliminar(ActionEvent event) {
        // Pide confirmacion antes de borrar
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar incidencia");
        confirm.setHeaderText("¿Eliminar la incidencia seleccionada?");
        confirm.setContentText("Incidencia #" + incidencia.numero() + "\n" + "Cliente: " + incidencia.cliente() + "\n" + "Descripción: " + incidencia.descripcion());

        // Muestra ventana de confirmación
        Optional<ButtonType> res = confirm.showAndWait();
        // Si se confirma, elimina la incidencia
        if (res.isEmpty() || res.get() != ButtonType.OK) return;

        // Intenta eliminar la incidencia
        String err = incidenciaService.eliminarIncidencia(incidencia.numero(), incidencia.cliente());
        if (err == null) {
            alerta(Alert.AlertType.INFORMATION, "Eliminada", "Incidencia eliminada", "Se eliminó la incidencia correctamente.");
            navegar(RutasVistas.GESTIONAR_INCIDENCIAS, "Gestionar Incidencias");
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "No se pudo eliminar", err);
        }
    }

    @FXML
    void handleReubicar(ActionEvent event) {
        // Obtiene habitacion seleccionada
        Habitacion seleccion = tablaHabitaciones.getSelectionModel().getSelectedItem();
        if (seleccion == null) {
            alerta(Alert.AlertType.WARNING, "Selección requerida", "No hay habitación seleccionada", "Selecciona una habitación PREMIUM de la lista.");
            return;
        }

        // Intenta cambiar el cliente a la nueva habitacion
        String err = incidenciaService.reubicarHabitacion(incidencia.idReserva(), incidencia.fechaInicioReserva(), incidencia.fechaFinReserva(), String.valueOf(seleccion.numPuerta()));

        if (err == null) {
            alerta(Alert.AlertType.INFORMATION, "Reubicación exitosa", "Habitación actualizada", "La reserva se reubicó a la habitación " + seleccion.numPuerta() + ".");
            navegar(RutasVistas.GESTIONAR_INCIDENCIAS, "Gestionar Incidencias");
        } else {
            alerta(Alert.AlertType.ERROR, "Error", "No se pudo reubicar", err);
        }
    }
}
