package cl.duoc.tecnorescate.controller;
import cl.duoc.tecnorescate.connection.ConexionBD;
import cl.duoc.tecnorescate.model.*;
import cl.duoc.tecnorescate.dao.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;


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
        clmEntidad.setCellValueFactory(d -> {
            String cod = d.getValue().getSolicitante();
            return new SimpleStringProperty(nombresSolicitantes.getOrDefault(cod, cod));
        });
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

    private Map<String, String> nombresSolicitantes = new HashMap<>();

    private void configBuscador(){
        listaFiltrada = new FilteredList<>(listaMaestra, orden -> true);
        tabla.setItems(listaFiltrada);
        txtBuscar.textProperty().addListener((obs,anterior,nuevo) -> aplicarBuscador());
        cmbTipos.valueProperty().addListener((obs,anterior,nuevo) -> aplicarBuscador());
    }

    private void aplicarBuscador() {
        String textoBusqueda = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().toLowerCase().trim();
        String tipoSeleccion = (cmbTipos.getValue() == null) ? "Todos" : cmbTipos.getValue();
        listaFiltrada.setPredicate(orden ->{
            boolean coincideTipo = switch (tipoSeleccion){
                case "Recuperacion Disco" -> orden instanceof RecuperacionDisco;
                case "Recuperacion Memoria" -> orden instanceof RecuperacionMemoria;
                default -> true;
            };
            if (!coincideTipo){
                return false;
            }
            if(textoBusqueda.isEmpty()){
                return true;
            }
            String codigoOrden = (orden.getCodigo() != null)? orden.getCodigo().toLowerCase() :"";
            String codigoSolicitante = (orden.getSolicitante() != null) ? orden.getSolicitante() : "";
            String nombreSolicitante = nombresSolicitantes.getOrDefault(codigoSolicitante, "").toLowerCase();

            return codigoOrden.contains(textoBusqueda)
                    || codigoSolicitante.toLowerCase().contains(textoBusqueda)
                    || nombreSolicitante.contains(textoBusqueda);
        });
    }

    private void cargar(){
        try {
            nombresSolicitantes = obtenerMapaSolicitantes();
            List<OrdenRecuperacion> todasLasOrdenes = new ArrayList<>();
            todasLasOrdenes.addAll(daoDisco.listar());
            todasLasOrdenes.addAll(daoMemoria.listar());
            todasLasOrdenes.sort(Comparator.comparing(OrdenRecuperacion::getCodigo));
            listaMaestra.setAll(todasLasOrdenes);
        } catch (Exception e){
            error(e);
        }
    }

    private Map<String, String> obtenerMapaSolicitantes() throws SQLException {
        Map<String, String> mapa = new HashMap<>();
        String sql = "SELECT codigo, nombre FROM Solicitante";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapa.put(rs.getString("codigo"), rs.getString("nombre"));
            }
        }
        return mapa;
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
            lblEstado.setText("Solicitud " + v.getCodigo() + " eliminado correctamente.");

        } catch (Exception e) {
            error(e);
        }
    }

    private void error(Exception e){
        lblEstado.setText("Error: "+ e.getMessage());
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }


}
