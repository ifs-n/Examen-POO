package cl.duoc.tecnorescate.controller;
import cl.duoc.tecnorescate.model.*;
import cl.duoc.tecnorescate.dao.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class MainController {
    @FXML
    private TableColumn<OrdenRecuperacion, String> clmCodigo,clmEntidad,clmEstado,clmResumen,clmTipo;
    @FXML
    private TableColumn<OrdenRecuperacion, Number> clmValor;
    @FXML
    private TableView<OrdenRecuperacion> tabla;

    @FXML
    private ComboBox<String> cmbTipos;

    @FXML
    private Label lblEstado;

    @FXML
    private TextField txtBuscar;

    private final RecuperacionDiscoDAO daoDisco = new RecuperacionDiscoDAO();
    private final RecuperacionMemoriaDAO daoMemoria = new RecuperacionMemoriaDAO();

    private final ObservableList<OrdenRecuperacion> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<OrdenRecuperacion> listaFiltrada;



    @FXML
    public void initialize(){
        cmbTipos.getItems().addAll("Todos","Recuperacion Disco","Recuperacion Memoria");
        cmbTipos.setValue("Todos");
        configBuscador();
        clmCodigo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCodigo()));
        clmEntidad.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getSolicitante()));
        clmEstado.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEstado()));
        clmResumen.setCellValueFactory(d -> {
            OrdenRecuperacion orden = d.getValue();
            if (orden instanceof Resumible resumible) {
                return new SimpleStringProperty(resumible.obtenerResumen());
            }
            return new SimpleStringProperty("");
        });
        clmTipo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getTipo()));
        clmValor.setCellValueFactory(d -> new javafx.beans.property.SimpleDoubleProperty(d.getValue().calcularValor()));
        cargar();
    }

    private void configBuscador(){
        listaFiltrada = new FilteredList<>(listaMaestra, orden -> true);
        tabla.setItems(listaFiltrada);
        txtBuscar.textProperty().addListener((obs,anterior,nuevo) -> aplicarBuscador());
        cmbTipos.valueProperty().addListener((obs,anterior,nuevo) -> aplicarBuscador());
    }

    private void aplicarBuscador() {
        String textoBusqueda = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().toLowerCase().trim();
        String tipoSeleccion = (cmbTipos.getValue() == null) ? "" : cmbTipos.getValue();
        listaFiltrada.setPredicate(orden ->{
            boolean coincideTipo = switch (tipoSeleccion){
                case "Recuperacion Disco" -> orden instanceof RecuperacionDisco;
                case "Recuperacion Memoria" -> orden instanceof RecuperacionMemoria;
                default -> true;
            };
            if (!coincideTipo){
                return false;
            }
            String codigoEntidad = orden.getCodigo().toLowerCase();
            String nombreEntidad = (orden.getSolicitante() != null) ? orden.getSolicitante().toLowerCase() : "";
            return codigoEntidad.contains(textoBusqueda) || orden.getCodigo().toLowerCase().contains(textoBusqueda);
        });
    }

    private void cargar(){
        try {
            List<OrdenRecuperacion> todasLasOrdenes = new ArrayList<>();
            todasLasOrdenes.addAll(daoDisco.listar());
            todasLasOrdenes.addAll(daoMemoria.listar());
            todasLasOrdenes.sort(Comparator.comparing(OrdenRecuperacion::getCodigo));
            listaMaestra.setAll(todasLasOrdenes);
        } catch (Exception e){
            error(e);
        }
    }

    @FXML
    private void eliminar() {
        try {
            OrdenRecuperacion v = tabla.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Seleccione una orden");
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText("¿Eliminar solicitud " + v.getCodigo() + "?");
            confirmacion.setContentText("Esta accion eliminará el registro de la base de datos.");

            if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }
            if (v instanceof RecuperacionDisco disco) {
                daoDisco.eliminar(disco);
            } else if (v instanceof RecuperacionMemoria memoria) {
                daoMemoria.eliminar(memoria);
            }
            cargar();
            lblEstado.setText("Solicitud" + v.getCodigo() + " eliminado correctamente.");

        } catch (Exception e) {
            error(e);
        }
    }

    private void error(Exception e){
        lblEstado.setText("Error: "+ e.getMessage());
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }


}
