package cl.duoc.agencia_ahhw.controller;

import cl.duoc.agencia_ahhw.model.AgenteTactico;
import cl.duoc.agencia_ahhw.model.MercenarioNevada;
import cl.duoc.agencia_ahhw.model.UnidadATP;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador de la ventana secundaria (formulario).
 * Recibe un mercenario para editar (o ninguno para registrar uno nuevo),
 * valida los datos y devuelve el resultado al controlador principal.
 */
public class FormMercenarioController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtAlias;
    @FXML private TextField txtSectorDespliegue;
    @FXML private TextField txtNivelPeligro;
    @FXML private ComboBox<String> cbEspecialidad;
    @FXML private TextField txtMisionesCompletadas;
    @FXML private TextField txtNivelImplante;
    @FXML private CheckBox chkImplanteActivo;
    @FXML private Button btnGuardar;
    @FXML private Label lblError;

    private MercenarioNevada mercenarioOriginal;
    private MercenarioNevada resultado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(AgenteTactico.TIPO, UnidadATP.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEspecialidad.setItems(FXCollections.observableArrayList(AgenteTactico.ESPECIALIDADES));
        actualizarCamposPorTipo();
    }

    /** Recibe desde la ventana principal el mercenario que se va a editar. */
    public void setMercenario(MercenarioNevada mercenario) {
        this.mercenarioOriginal = mercenario;
        lblTitulo.setText("Editar mercenario");
        btnGuardar.setText("Guardar cambios");

        cbTipo.setValue(mercenario.getTipo());
        cbTipo.setDisable(true);
        txtAlias.setText(mercenario.getAlias());
        txtSectorDespliegue.setText(mercenario.getSectorDespliegue());
        txtNivelPeligro.setText(String.valueOf(mercenario.getNivelPeligro()));
        if (mercenario instanceof AgenteTactico agente) {
            cbEspecialidad.setValue(agente.getEspecialidad());
            txtMisionesCompletadas.setText(String.valueOf(agente.getMisionesCompletadas()));
        } else if (mercenario instanceof UnidadATP atp) {
            txtNivelImplante.setText(String.valueOf(atp.getNivelImplante()));
            chkImplanteActivo.setSelected(atp.isImplanteActivo());
        }
    }

    /** Devuelve a la ventana principal el mercenario creado/editado, o null si se canceló. */
    public MercenarioNevada getResultado() {
        return resultado;
    }

    @FXML
    private void onGuardar() {
        try {
            MercenarioNevada mercenario = crearMercenarioDesdeFormulario();
            if (mercenarioOriginal != null) {
                mercenario.setId(mercenarioOriginal.getId());
            }
            resultado = mercenario;
            cerrarVentana();
        } catch (IllegalArgumentException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        resultado = null;
        cerrarVentana();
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
            if (cbEspecialidad.getValue() == null) {
                throw new IllegalArgumentException("Selecciona la especialidad del agente.");
            }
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

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }
}
