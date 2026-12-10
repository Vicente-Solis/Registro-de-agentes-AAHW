package cl.duoc.agencia_ahhw.controller;

import cl.duoc.agencia_ahhw.dao.MercenarioNevadaDAO;
import cl.duoc.agencia_ahhw.dao.MercenarioNevadaDAOImpl;
import cl.duoc.agencia_ahhw.dao.PersistenciaException;
import cl.duoc.agencia_ahhw.model.MercenarioNevada;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;

/**
 * Controlador de la ventana principal (tabla de mercenarios).
 * Abre la ventana secundaria del formulario para registrar o editar.
 */
public class MainController {

    private final MercenarioNevadaDAO dao = new MercenarioNevadaDAOImpl();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private static final String RUTA_FORMULARIO = "/cl/duoc/agencia_ahhw/form-mercenario.fxml";

    @FXML private TableView<MercenarioNevada> tabla;
    @FXML private TableColumn<MercenarioNevada, Integer> colId;
    @FXML private TableColumn<MercenarioNevada, String> colTipo;
    @FXML private TableColumn<MercenarioNevada, String> colAlias;
    @FXML private TableColumn<MercenarioNevada, String> colSector;
    @FXML private TableColumn<MercenarioNevada, Integer> colPeligro;
    @FXML private TableColumn<MercenarioNevada, String> colCosto;

    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colAlias.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlias()));
        colSector.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSectorDespliegue()));
        colPeligro.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNivelPeligro()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoDespliegue())));
        tabla.setPlaceholder(new Label("No hay mercenarios registrados en la Agencia A.A.H.W."));

        cargarTabla();
    }

    @FXML
    private void onNuevo() {
        MercenarioNevada nuevo = abrirFormulario(null);
        if (nuevo == null) {
            mostrarInfo("Registro cancelado.");
            return;
        }
        try {
            dao.insertar(nuevo);
            cargarTabla();
            mostrarExito(describir(nuevo) + " registrado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        MercenarioNevada seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un mercenario de la tabla para editar.");
            return;
        }
        MercenarioNevada editado = abrirFormulario(seleccionado);
        if (editado == null) {
            mostrarInfo("Edición cancelada.");
            return;
        }
        try {
            dao.actualizar(editado);
            cargarTabla();
            mostrarExito(describir(editado) + " actualizado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        MercenarioNevada seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un mercenario de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    /**
     * Abre la ventana del formulario y espera a que se cierre.
     * @param mercenario el mercenario a editar, o null para registrar uno nuevo
     * @return el mercenario que devolvió el formulario, o null si se canceló
     */
    private MercenarioNevada abrirFormulario(MercenarioNevada mercenario) {
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource(RUTA_FORMULARIO));
            Parent raiz = loader.load();

            FormMercenarioController formController = loader.getController();
            if (mercenario != null) {
                formController.setMercenario(mercenario);
            }

            Stage ventana = new Stage();
            ventana.setTitle(mercenario == null ? "Nuevo mercenario" : "Editar mercenario");
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            ventana.setResizable(false);
            ventana.setScene(new Scene(raiz));
            ventana.showAndWait();

            return formController.getResultado();
        } catch (IOException e) {
            mostrarError("No fue posible abrir el formulario: " + e.getMessage());
            return null;
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private String describir(MercenarioNevada mercenario) {
        return mercenario.getAlias() + " (" + mercenario.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}

