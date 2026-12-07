package cl.duoc.tecnorescate.controller;
import cl.duoc.tecnorescate.connection.ConexionBD;
import cl.duoc.tecnorescate.model.*;
import cl.duoc.tecnorescate.dao.*;
import cl.duoc.tecnorescate.repository.OrdenRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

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
    private Label lblEstado, lblTotalSolicitudes, lblSumaValores;

    @FXML
    private TextField txtBuscar;

    private final ObservableList<OrdenRecuperacion> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<OrdenRecuperacion> listaFiltrada;
    private final OrdenRepository repository = new OrdenRepository();
    private Map<String, String> nombresSolicitantes = new HashMap<>();
    private Map<String, Double> valoresFinales = new HashMap<>();



    @FXML
    public void initialize(){
        cmbTipos.getItems().addAll("Todos","Recuperacion Disco","Recuperacion Memoria");
        cmbTipos.setValue("Todos");
        configBuscador();
        configurarEstilosFilas();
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
        clmValor.setCellValueFactory(d -> new SimpleDoubleProperty(
                valoresFinales.getOrDefault(d.getValue().getCodigo(), d.getValue().calcularValor())
        ));
        cargar();
    }

    private void configurarEstilosFilas() {
        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(OrdenRecuperacion item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.getEstado() == null) {
                    setStyle("");
                } else {
                    switch (item.getEstado().toLowerCase()) {
                        case "pendiente" -> setStyle("-fx-background-color: #FFF3CD;");
                        case "en proceso" -> setStyle("-fx-background-color: #CCE5FF;");
                        case "finalizada" -> setStyle("-fx-background-color: #D4EDDA;");
                        default -> setStyle("");
                    }
                }
            }
        });
    }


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
            nombresSolicitantes.clear();
            for (Solicitante s : repository.listarSolicitantes()) {
                nombresSolicitantes.put(s.getCodigo(), s.getNombre());
            }

            List<OrdenRecuperacion> todasLasOrdenes = repository.listarTodas();
            valoresFinales.clear();
            for (OrdenRecuperacion o : todasLasOrdenes) {
                valoresFinales.put(o.getCodigo(), repository.calcularValorFinal(o));
            }
            listaMaestra.setAll(todasLasOrdenes);
            tabla.refresh();

            actualizarResumenTotales(todasLasOrdenes);
        } catch (Exception e){
            error(e);
        }
    }

    private void actualizarResumenTotales(List<OrdenRecuperacion> ordenes) {

        int cantidadSolicitudes = ordenes.size();

        double sumaValores = valoresFinales.values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        lblTotalSolicitudes.setText("Total solicitudes: " + cantidadSolicitudes);
        lblSumaValores.setText(String.format("Valor total: $%,.0f", sumaValores));
    }



    @FXML
    private void agregar(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/registro-solicitud.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Nueva Solicitud de Recuperación");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tabla.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();
            cargar();
            lblEstado.setText("Tabla actualizada.");

        } catch (Exception e){
            error(e);
        }
    }

    @FXML
    private void editar(){
        try {
            OrdenRecuperacion seleccionada = tabla.getSelectionModel().getSelectedItem();
            if (seleccionada == null) {
                throw new IllegalArgumentException("Seleccione una solicitud para editar");
            }
            if ("Finalizada".equalsIgnoreCase(seleccionada.getEstado())) {
                throw new IllegalStateException("R1: Una solicitud Finalizada no puede editarse.");
            }
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/registro-solicitud.fxml"));
            Parent root = loader.load();
            ControllerSolicitudes ctrlSecundario = loader.getController();
            ctrlSecundario.cargarOrdenParaEditar(seleccionada);

            Stage stage = new Stage();
            stage.setTitle("Editar Solicitud");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tabla.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.showAndWait();
            cargar();
        } catch (Exception e){
            error(e);
        }
    }

    @FXML
    private void eliminar() {
        try {
            OrdenRecuperacion v = tabla.getSelectionModel().getSelectedItem();
            if (v == null) throw new IllegalArgumentException("Seleccione una orden");
            if ("Finalizada".equalsIgnoreCase(v.getEstado())) {
                throw new IllegalStateException("R1: Una solicitud Finalizada no puede eliminarse.");
            }
            Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacion.setTitle("Confirmar eliminación");
            confirmacion.setHeaderText("¿Eliminar solicitud " + v.getCodigo() + "?");
            confirmacion.setContentText("Esta accion eliminará el registro de la base de datos.");

            if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                return;
            }

            // Reemplaza los dos if/instanceof de los DAOs por una sola llamada:
            repository.eliminar(v);

            cargar();
            lblEstado.setText("Solicitud " + v.getCodigo() + " eliminada correctamente.");

        } catch (Exception e) {
            error(e);
        }
    }

    private void error(Exception e){
        lblEstado.setText("Error: "+ e.getMessage());
        new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
    }
}
