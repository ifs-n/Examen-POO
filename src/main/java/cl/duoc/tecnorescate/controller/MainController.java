package cl.duoc.tecnorescate.controller;
import cl.duoc.tecnorescate.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;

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

    @FXML
    private void initialize(){
        cmbTipos.getItems().addAll("Todos","Recuperacion Disco","Recuperacion Memoria");
        cmbTipos.getSelectionModel().selectFirst();
        cmbTipos.setOnAction(e -> actualizarMostrar());
        actualizarMostrar();
        clmCodigo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getCodigo()));
        clmEntidad.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getSolicitante()));
        clmEstado.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getEstado()));
        clmResumen.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().));
        clmTipo.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getTipo()));



    }

    private void actualizarMostrar(){

    }
}
