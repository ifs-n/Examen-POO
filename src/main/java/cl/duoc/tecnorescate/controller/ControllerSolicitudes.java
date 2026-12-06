package cl.duoc.tecnorescate.controller;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;


public class ControllerSolicitudes {

    @FXML
    private ComboBox<String> cmbEstado,cmbSolicitud,cmbTipo;

    @FXML
    private Label lblMensaje;

    @FXML
    private TextField txtCantidad,txtCodigo,txtCorreo,txtDescripcion,txtNombre,txtResumen1,txtResumen2;


}
