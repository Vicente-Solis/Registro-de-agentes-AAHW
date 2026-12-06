package cl.duoc.agencia_ahhw.controller;

import cl.duoc.agencia_ahhw.dao.MercenarioNevadaDAO;
import cl.duoc.agencia_ahhw.dao.PersistenciaException;
import cl.duoc.agencia_ahhw.model.AgenteTactico;
import cl.duoc.agencia_ahhw.model.MercenarioNevada;
import cl.duoc.agencia_ahhw.model.UnidadATP;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class MainController {

    // =====================================================================
    // Asigna aquí tu implementación de MercenarioNevadaDAO cuando exista
    // (por ejemplo: = new MercenarioNevadaDAOImpl();).
    // Mientras sea null, la ventana abre y muestra un aviso en vez de fallar.
    // =====================================================================
    private final MercenarioNevadaDAO dao = null;

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtAlias;
    @FXML private TextField txtSectorDespliegue;
    @FXML private TextField txtNivelPeligro;
    @FXML private ComboBox<String> cbEspecialidad;
    @FXML private TextField txtMisionesCompletadas;
    @FXML private TextField txtNivelImplante;
    @FXML private CheckBox chkImplanteActivo;
    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<MercenarioNevada> tabla;
    @FXML private TableColumn<MercenarioNevada, Integer> colId;
    @FXML private TableColumn<MercenarioNevada, String> colTipo;
    @FXML private TableColumn<MercenarioNevada, String> colAlias;
    @FXML private TableColumn<MercenarioNevada, String> colSector;
    @FXML private TableColumn<MercenarioNevada, Integer> colPeligro;
    @FXML private TableColumn<MercenarioNevada, String> colCosto;

    @FXML private Label lblMensaje;

    private MercenarioNevada mercenarioEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(AgenteTactico.TIPO, UnidadATP.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEspecialidad.setItems(FXCollections.observableArrayList(AgenteTactico.ESPECIALIDADES));

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colAlias.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAlias()));
        colSector.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSectorDespliegue()));
        colPeligro.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getNivelPeligro()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoDespliegue())));
        tabla.setPlaceholder(new Label("No hay mercenarios registrados en la Agencia A.A.H.W."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        MercenarioNevada mercenario;
        try {
            mercenario = crearMercenarioDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (mercenarioEnEdicion == null) {
                dao.insertar(mercenario);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(mercenario) + " registrado correctamente.");
            } else {
                mercenario.setId(mercenarioEnEdicion.getId());
                dao.actualizar(mercenario);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(mercenario) + " actualizado correctamente.");
            }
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
        mercenarioEnEdicion = seleccionado;
        cbTipo.setValue(seleccionado.getTipo());
        cbTipo.setDisable(true);
        txtAlias.setText(seleccionado.getAlias());
        txtSectorDespliegue.setText(seleccionado.getSectorDespliegue());
        txtNivelPeligro.setText(String.valueOf(seleccionado.getNivelPeligro()));
        if (seleccionado instanceof AgenteTactico agente) {
            cbEspecialidad.setValue(agente.getEspecialidad());
            txtMisionesCompletadas.setText(String.valueOf(agente.getMisionesCompletadas()));
        } else if (seleccionado instanceof UnidadATP atp) {
            txtNivelImplante.setText(String.valueOf(atp.getNivelImplante()));
            chkImplanteActivo.setSelected(atp.isImplanteActivo());
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtAlias.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        MercenarioNevada seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un mercenario de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (mercenarioEnEdicion != null && mercenarioEnEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        if (!hayDao()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de MercenarioNevadaDAO asignada en MainController.");
            return false;
        }
        return true;
    }

    private MercenarioNevada crearMercenarioDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de mercenario.");
        }
        String alias = txtAlias.getText();
        String sector = txtSectorDespliegue.getText();
        int peligro = leerEntero(txtNivelPeligro.getText(), "El nivel de peligro debe ser un número entero.");

        if (AgenteTactico.TIPO.equals(tipo)) {
            int misiones = leerEntero(txtMisionesCompletadas.getText(),
                    "Las misiones completadas deben ser un número entero.");
            return new AgenteTactico(alias, sector, peligro, cbEspecialidad.getValue(), misiones);
        }
        int implante = leerEntero(txtNivelImplante.getText(), "El nivel de implante debe ser un número entero.");
        return new UnidadATP(alias, sector, peligro, implante, chkImplanteActivo.isSelected());
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esAgente = AgenteTactico.TIPO.equals(cbTipo.getValue());
        boolean esAtp = UnidadATP.TIPO.equals(cbTipo.getValue());
        cbEspecialidad.setDisable(!esAgente);
        txtMisionesCompletadas.setDisable(!esAgente);
        txtNivelImplante.setDisable(!esAtp);
        chkImplanteActivo.setDisable(!esAtp);
    }

    private void limpiarFormulario() {
        mercenarioEnEdicion = null;
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        txtAlias.clear();
        txtSectorDespliegue.clear();
        txtNivelPeligro.clear();
        cbEspecialidad.setValue(null);
        txtMisionesCompletadas.clear();
        txtNivelImplante.clear();
        chkImplanteActivo.setSelected(false);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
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
