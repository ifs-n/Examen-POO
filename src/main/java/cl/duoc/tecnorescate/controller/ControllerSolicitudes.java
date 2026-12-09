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
    private ComboBox<String> cmbEstado,cmbSolicitud,cmbTipo,cmbPrioridad,cmbMedio,cmbEntrega;

    @FXML
    private Label lblMensaje,lblGigabytes,lblPrioridad,lblMedio,lblEntrega;

    @FXML
    private TextField txtCantidad,txtCodigo,txtCorreo,txtDescripcion,txtNombre,txtGigabytes;

    private Map<String,String[]> datosSolicitantes = new HashMap<>();
    private OrdenRecuperacion ordenEdicion = null;

    private final OrdenRepository repository = new OrdenRepository();

    @FXML
    public void initialize(){
        cmbTipo.getItems().setAll("Recuperacion Disco", "Recuperacion Memoria");
        cmbTipo.getSelectionModel().selectFirst();
        cmbEstado.getItems().setAll("Pendiente", "En proceso", "Finalizada");
        cmbEstado.setValue("Pendiente");
        cmbEstado.setDisable(true);
        cmbPrioridad.getItems().setAll("normal", "urgente");
        cmbPrioridad.setValue("normal");
        cmbMedio.getItems().setAll("USB", "SD");
        cmbMedio.setValue("USB");
        cmbEntrega.getItems().setAll("digital", "copia fisica");
        cmbEntrega.setValue("digital");
        cargarSolictantesExistentes();
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarSegunTipo(nuevo));
        actualizarSegunTipo(cmbTipo.getValue());
        cmbSolicitud.valueProperty().addListener((obs, anterior, codigoSel) -> autocompletarSolicitante(codigoSel));
        lblMensaje.setText("Complete los datos de la solicitud.");
        txtCodigo.setDisable(true);

        if (ordenEdicion == null) {
            cargarPreviewCodigoOrden();
        }
    }

    private void actualizarSegunTipo(String tipo) {
        boolean esDisco = "Recuperacion Disco".equals(tipo);
        lblGigabytes.setVisible(esDisco);
        lblGigabytes.setManaged(esDisco);
        txtGigabytes.setVisible(esDisco);
        txtGigabytes.setManaged(esDisco);
        lblPrioridad.setVisible(esDisco);
        lblPrioridad.setManaged(esDisco);
        cmbPrioridad.setVisible(esDisco);
        cmbPrioridad.setManaged(esDisco);

        lblMedio.setVisible(!esDisco);
        lblMedio.setManaged(!esDisco);
        cmbMedio.setVisible(!esDisco);
        cmbMedio.setManaged(!esDisco);
        lblEntrega.setVisible(!esDisco);
        lblEntrega.setManaged(!esDisco);
        cmbEntrega.setVisible(!esDisco);
        cmbEntrega.setManaged(!esDisco);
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

        String estadoActual = orden.getEstado();
        cmbEstado.setDisable(false);

        if ("Pendiente".equalsIgnoreCase(estadoActual)) {
            cmbEstado.getItems().setAll("Pendiente", "En proceso", "Finalizada");
        } else if ("En proceso".equalsIgnoreCase(estadoActual)) {
            cmbEstado.getItems().setAll("En proceso", "Finalizada");
        } else if ("Finalizada".equalsIgnoreCase(estadoActual)) {
            cmbEstado.getItems().setAll("Finalizada");
            cmbEstado.setDisable(true); // No puede volver a ningún estado anterior
        }

        cmbEstado.setValue(estadoActual);
        cmbSolicitud.setValue(orden.getSolicitante());
        autocompletarSolicitante(orden.getSolicitante());

        cmbTipo.setDisable(true);

        if (orden instanceof RecuperacionDisco disco) {
            cmbTipo.setValue("Recuperacion Disco");
            txtGigabytes.setText(String.valueOf(disco.getGigabyte()));
            cmbPrioridad.setValue(disco.isPrioridad() ? "urgente" : "normal");
        } else if (orden instanceof RecuperacionMemoria memoria) {
            cmbTipo.setValue("Recuperacion Memoria");
            cmbMedio.setValue(memoria.getMedio());
            cmbEntrega.setValue(memoria.isEntrega() ? "copia fisica" : "digital");
        }

        lblMensaje.setText("Editando solicitud " + orden.getCodigo());
    }

    private int nivelEstado(String estado) {
        if ("Pendiente".equalsIgnoreCase(estado)) return 1;
        if ("En proceso".equalsIgnoreCase(estado)) return 2;
        if ("Finalizada".equalsIgnoreCase(estado)) return 3;
        return 0;
    }

    private void validarTransicionEstado(String estadoAnterior, String estadoNuevo) {
        if (nivelEstado(estadoNuevo) < nivelEstado(estadoAnterior)) {
            throw new IllegalArgumentException(
                    "Regla R1: No se permite retroceder el estado de '" + estadoAnterior + "' a '" + estadoNuevo + "'."
            );
        }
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

            if (descripcion.isEmpty() || cantidadTexto.isEmpty()) {
                throw new IllegalArgumentException("Complete descripción y cantidad de equipos.");
            }
            if (ordenEdicion != null && codigo.isEmpty()) {
                throw new IllegalArgumentException("El código de la orden a editar no puede estar vacío.");
            }

            int cantidad = Integer.parseInt(cantidadTexto);
            if (cantidad <= 0 || cantidad > 100) {
                throw new IllegalArgumentException("La cantidad de equipos debe estar entre 1 y 100.");
            }

            boolean esNuevoSolicitante = "Nuevo Solicitante".equals(seleccionSolicitante);
            String nombreNuevo = txtNombre.getText().trim();
            String correoNuevo = txtCorreo.getText().trim();
            String codigoSolicitante = esNuevoSolicitante ? "TEMP" : seleccionSolicitante;

            if (esNuevoSolicitante && (nombreNuevo.isEmpty() || correoNuevo.isEmpty())) {
                throw new IllegalArgumentException("Ingrese nombre y correo del nuevo solicitante.");
            }

            OrdenRecuperacion orden;

            if ("Recuperacion Disco".equals(tipo)) {
                String gbTexto = txtGigabytes.getText().trim();
                if (gbTexto.isEmpty()) {
                    throw new IllegalArgumentException("Ingrese la cantidad de Gigabytes.");
                }
                int gigabytes = Integer.parseInt(gbTexto);
                if (gigabytes <= 0) {
                    throw new IllegalArgumentException("Los Gigabytes deben ser mayores a 0.");
                }
                boolean prioridad = "urgente".equalsIgnoreCase(cmbPrioridad.getValue());
                orden = new RecuperacionDisco(codigo, descripcion, cantidad, estado, codigoSolicitante, gigabytes, prioridad);

            } else {
                String medio = cmbMedio.getValue();
                if (medio == null || medio.isEmpty()) {
                    throw new IllegalArgumentException("Seleccione el tipo de memoria (USB o SD).");
                }
                boolean entregaFisica = "copia fisica".equalsIgnoreCase(cmbEntrega.getValue());
                orden = new RecuperacionMemoria(codigo, descripcion, cantidad, estado, codigoSolicitante, medio, entregaFisica);
            }

            if (ordenEdicion != null) {
                validarTransicionEstado(ordenEdicion.getEstado(), estado);
            } else {

                if (orden instanceof RecuperacionDisco && repository.contarTotalDiscosActivos() >= 10) {
                    throw new IllegalStateException("Capacidad máxima alcanzada: no pueden existir más de 10 solicitudes de disco activas.");
                }
                if (orden instanceof RecuperacionMemoria && repository.contarTotalMemoriasActivas() >= 8) {
                    throw new IllegalStateException("Capacidad máxima alcanzada: no pueden existir más de 8 solicitudes de memoria activas.");
                }
            }

            if (esNuevoSolicitante) {
                Solicitante nuevoSolicitante = new Solicitante(null, nombreNuevo, correoNuevo);
                repository.guardarSolicitante(nuevoSolicitante);
                orden.setSolicitante(nuevoSolicitante.getCodigo());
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

    private void cargarPreviewCodigoOrden() {
        try {
            String proximoCodigo = repository.obtenerProximoCodigoOrden();
            txtCodigo.setText(proximoCodigo);
        } catch (Exception e) {
            txtCodigo.clear();
            txtCodigo.setPromptText("Se asignará al guardar");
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
        txtGigabytes.clear();
        cmbPrioridad.setValue("normal");
        cmbMedio.setValue("USB");
        cmbEntrega.setValue("digital");

        cmbSolicitud.setValue("Nuevo Solicitante");
        txtNombre.clear();
        txtCorreo.clear();
        txtNombre.setDisable(false);
        txtCorreo.setDisable(false);

        lblMensaje.setText("Campos limpiados.");
    }
}
