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
    private void initialize(){
        cmbTipos.getItems().addAll("Todos","Recuperacion Disco","Recuperacion Memoria");
        cmbTipos.getSelectionModel().selectFirst();
        cmbTipos.setOnAction(e -> actualizarMostrar());
        actualizarMostrar();
        clmCodigo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCodigo()));
        clmEntidad.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getSolicitante().getNombre()));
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
        tabla.getSelectionModel().selectedItemProperty().addListener((obs, ant, act) -> {
            if (act != null) mostrar(act);
        });
        cargar();


    }

    private void actualizarMostrar(){

    }

    private void mostrar(OrdenRecuperacion v){

    }

    private void buscador(){
        listaFiltrada = new FilteredList<>(listaMaestra, orden -> true);
        tabla.setItems(listaFiltrada);
        txtBuscar.textProperty().addListener((observable,valorAnterior,valorNuevo) ->{
            listaFiltrada.setPredicate(orden ->{
                if (valorNuevo == null || valorNuevo.trim().isEmpty()) {
                    return true;
                }
                String filtro = valorNuevo.toLowerCase().trim();
                String codigoEntidad = orden.getSolicitante().getCodigo().toLowerCase();
                String nombreEntidad = orden.getSolicitante().getNombre().toLowerCase();
                return codigoEntidad.contains(filtro) || nombreEntidad.contains(filtro);
            });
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

    private void error(Exception e){
        lblEstado.setText("Error: "+ e.getMessage());
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }


}
