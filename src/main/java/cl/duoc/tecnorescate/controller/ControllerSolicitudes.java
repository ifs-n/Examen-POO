package cl.duoc.tecnorescate.controller;
import cl.duoc.tecnorescate.connection.ConexionBD;

import cl.duoc.tecnorescate.model.OrdenRecuperacion;
import cl.duoc.tecnorescate.model.RecuperacionDisco;
import cl.duoc.tecnorescate.model.RecuperacionMemoria;
import cl.duoc.tecnorescate.model.Solicitante;
import cl.duoc.tecnorescate.repository.OrdenRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class ControllerSolicitudes {

    @FXML
    private ComboBox<String> cmbEstado,cmbSolicitud,cmbTipo;

    @FXML
    private Label lblMensaje,lblResumen1,lblResumen2;

    @FXML
    private TextField txtCantidad,txtCodigo,txtCorreo,txtDescripcion,txtNombre,txtResumen1,txtResumen2;

    private Map<String,String[]> datosSolicitantes = new HashMap<>();
    private OrdenRecuperacion ordenEdicion = null;

    private final OrdenRepository repository = new OrdenRepository();

    @FXML
    public void initialize(){
        cmbTipo.getItems().setAll("Recuperacion Disco","Recuperacion Memoria");
        cmbTipo.getSelectionModel().selectFirst();
        cmbEstado.getItems().setAll("Pendiente", "En proceso", "Finalizada");
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);
        cargarSolictantesExistentes();
        cmbTipo.valueProperty().addListener(((obs,anterior,nuevo) -> actualizarSegunTipo(nuevo)));
        actualizarSegunTipo(cmbTipo.getValue());
        cmbSolicitud.valueProperty().addListener(((obs, anterior, codigoSel) -> autocompletarSolicitante(codigoSel)));
        lblMensaje.setText("Complete los datos de la solicitud.");
    }

    private void actualizarSegunTipo(String tipo){
        if("Recuperacion Disco".equals(tipo)){
            lblResumen1.setText("Gigabytes:");
            txtResumen1.setPromptText("ej: 500");
            lblResumen2.setText("Prioridad:");
            txtResumen2.setPromptText("urgente / normal");
        } else if("Recuperacion Memoria".equals(tipo)) {
            lblResumen1.setText("Tipo de Memoria");
            txtResumen1.setPromptText("USB o SD");
            lblResumen2.setText("Tipo de entrega:");
            txtResumen2.setPromptText("Copia fisica / digital");

        }
    }

    private void cargarSolictantesExistentes(){
        datosSolicitantes.clear();
        cmbSolicitud.getItems().clear();
        cmbSolicitud.getItems().add("Nuevo Solicitante");

        for (Solicitante s : repository.listarSolicitantes()) {
            datosSolicitantes.put(s.getCodigo(), new String[]{s.getNombre(), s.getCorreo()});
            cmbSolicitud.getItems().add(s.getCodigo());
        }
        cmbSolicitud.setValue("Nuevo Solicitante");
    }

    private void autocompletarSolicitante(String seleccion){
        if (seleccion == null || "Nuevo Solicitante".equals(seleccion)) {
            txtNombre.clear();
            txtCorreo.clear();
            txtNombre.setDisable(false);
            txtCorreo.setDisable(false);
        } else if (datosSolicitantes.containsKey(seleccion)) {
            String[] info = datosSolicitantes.get(seleccion);
            txtNombre.setText(info[0]);
            txtCorreo.setText(info[1]);
            txtNombre.setDisable(true);
            txtCorreo.setDisable(true);
        }
    }

    public void cargarOrdenParaEditar(OrdenRecuperacion orden) {
        this.ordenEdicion = orden;

        txtCodigo.setText(orden.getCodigo());
        txtCodigo.setDisable(true);

        txtDescripcion.setText(orden.getDescripcion());
        txtCantidad.setText(String.valueOf(orden.getCantidadEquipos()));

        cmbEstado.setValue(orden.getEstado());
        cmbEstado.setDisable(false);

        cmbSolicitud.setValue(orden.getSolicitante());
        autocompletarSolicitante(orden.getSolicitante()); // Asegura el autocompletado y bloqueo

        cmbTipo.setDisable(true);

        if (orden instanceof RecuperacionDisco disco) {
            cmbTipo.setValue("Recuperacion Disco");
            txtResumen1.setText(String.valueOf(disco.getGigabyte()));
            txtResumen2.setText(disco.isPrioridad() ? "urgente" : "normal");
        } else if (orden instanceof RecuperacionMemoria memoria) {
            cmbTipo.setValue("Recuperacion Memoria");
            txtResumen1.setText(memoria.getMedio());
            txtResumen2.setText(memoria.isEntrega() ? "copia fisica" : "digital");
        }

        lblMensaje.setText("Editando solicitud " + orden.getCodigo());
    }

    @FXML
    private void registrar() {
        try {
            String codigo = txtCodigo.getText().trim();
            String descripcion = txtDescripcion.getText().trim();
            String cantidadTexto = txtCantidad.getText().trim();
            String tipo = cmbTipo.getValue();
            String estado = cmbEstado.getValue();
            String seleccionSolicitante = cmbSolicitud.getValue();

            if (codigo.isEmpty() || descripcion.isEmpty() || cantidadTexto.isEmpty()) {
                throw new IllegalArgumentException("Complete código, descripción y cantidad de equipos.");
            }

            int cantidad = Integer.parseInt(cantidadTexto);
            if (cantidad <= 0) {
                throw new IllegalArgumentException("La cantidad debe ser mayor a 0.");
            }


            boolean esNuevoSolicitante = "Nuevo Solicitante".equals(seleccionSolicitante);
            String codigoSolicitante;
            String nombreNuevo = txtNombre.getText().trim();
            String correoNuevo = txtCorreo.getText().trim();

            if (esNuevoSolicitante) {
                if (nombreNuevo.isEmpty() || correoNuevo.isEmpty()) {
                    throw new IllegalArgumentException("Ingrese nombre y correo del nuevo solicitante.");
                }
                // 🔥🔥🔥🔥 ESTO HAY QUE MOVERLO AL DAO DEL SOLICITANTE ESTA AQUI PARA QUE FUNCIONE POR AHORA.

                int maxNum = repository.listarSolicitantes().stream()
                        .map(Solicitante::getCodigo)
                        .filter(c -> c != null && c.matches("^ENT-[0-9]{4}$"))
                        .mapToInt(c -> Integer.parseInt(c.substring(4)))
                        .max()
                        .orElse(0);

                codigoSolicitante = String.format("ENT-%04d", maxNum + 1);
            } else {
                codigoSolicitante = seleccionSolicitante;
            }

            String res1 = txtResumen1.getText().trim();
            String res2 = txtResumen2.getText().trim();
            OrdenRecuperacion orden;

            if ("Recuperacion Disco".equals(tipo)) {
                int gigabytes = Integer.parseInt(res1);
                if (gigabytes <= 0) {
                    throw new IllegalArgumentException("Los Gigabytes deben ser mayores a 0.");
                }
                if (!res2.equalsIgnoreCase("urgente") && !res2.equalsIgnoreCase("normal")) {
                    throw new IllegalArgumentException("La prioridad debe ser 'urgente' o 'normal'.");
                }
                boolean prioridad = res2.equalsIgnoreCase("urgente");
                orden = new RecuperacionDisco(codigo, descripcion, cantidad, estado, codigoSolicitante, gigabytes, prioridad);

            } else {
                if (res1.isEmpty()) {
                    throw new IllegalArgumentException("Ingrese el tipo de memoria (USB o SD).");
                }
                boolean entregaFisica;
                if (res2.equalsIgnoreCase("copia fisica") || res2.equalsIgnoreCase("copia física")) {
                    entregaFisica = true;
                } else if (res2.equalsIgnoreCase("digital")) {
                    entregaFisica = false;
                } else {
                    throw new IllegalArgumentException("El tipo de entrega debe ser 'copia fisica' o 'digital'.");
                }
                orden = new RecuperacionMemoria(codigo, descripcion, cantidad, estado, codigoSolicitante, res1, entregaFisica);
            }

            if (esNuevoSolicitante) {
                repository.guardarSolicitante(new Solicitante(codigoSolicitante, nombreNuevo, correoNuevo));
            }

            if (ordenEdicion == null) {
                repository.guardar(orden);
            } else {
                repository.actualizar(orden);
            }

            ((Stage) txtCodigo.getScene().getWindow()).close();

        } catch (NumberFormatException e) {
            mostrarError("Cantidad y Gigabytes deben ser números enteros válidos.");
        } catch (Exception e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setText(mensaje);
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Validación");
        alerta.setHeaderText("No se pudo guardar la solicitud");
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }

    @FXML
    private void limpiar() {
        if (ordenEdicion == null) {
            txtCodigo.clear();
            cmbTipo.setValue("Recuperacion Disco");
            cmbEstado.setValue("Pendiente");
        }

        txtDescripcion.clear();
        txtCantidad.clear();
        txtResumen1.clear();
        txtResumen2.clear();

        cmbSolicitud.setValue("Nuevo Solicitante");
        txtNombre.clear();
        txtCorreo.clear();
        txtNombre.setDisable(false);
        txtCorreo.setDisable(false);

        lblMensaje.setText("Campos limpiados.");
    }

}
