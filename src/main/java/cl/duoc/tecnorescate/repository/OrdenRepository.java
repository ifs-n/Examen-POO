package cl.duoc.tecnorescate.repository;

import cl.duoc.tecnorescate.dao.RecuperacionDiscoDAO;
import cl.duoc.tecnorescate.dao.RecuperacionMemoriaDAO;
import cl.duoc.tecnorescate.dao.SolicitanteDAO;
import cl.duoc.tecnorescate.model.OrdenRecuperacion;
import cl.duoc.tecnorescate.model.RecuperacionDisco;
import cl.duoc.tecnorescate.model.RecuperacionMemoria;
import cl.duoc.tecnorescate.model.Solicitante;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrdenRepository {

    private static final int MAX_ORDENES_POR_SOLICITANTE = 5;
    private static final int ORDENES_PARA_DESCUENTO = 3;
    private static final double PORCENTAJE_DESCUENTO = 0.10;
    private static final int MAX_GLOBAL_DISCO_ACTIVAS = 10;
    private static final int MAX_GLOBAL_MEMORIA_ACTIVAS = 8;

    private final RecuperacionDiscoDAO discoDAO;
    private final RecuperacionMemoriaDAO memoriaDAO;
    private final SolicitanteDAO solicitanteDAO;



    public OrdenRepository() {
        this.discoDAO = new RecuperacionDiscoDAO();
        this.memoriaDAO = new RecuperacionMemoriaDAO();
        this.solicitanteDAO = new SolicitanteDAO();
    }


    public OrdenRepository(RecuperacionDiscoDAO discoDAO, RecuperacionMemoriaDAO memoriaDAO, SolicitanteDAO solicitanteDAO) {
        this.discoDAO = discoDAO;
        this.memoriaDAO = memoriaDAO;
        this.solicitanteDAO = solicitanteDAO;
    }

    public List<OrdenRecuperacion> listarTodas() {
        List<OrdenRecuperacion> todas = new ArrayList<>();
        todas.addAll(discoDAO.listar());
        todas.addAll(memoriaDAO.listar());
        todas.sort(Comparator.comparing(
                OrdenRecuperacion::getCodigo,
                Comparator.nullsLast(String::compareToIgnoreCase)
        ));
        return todas;
    }

    public List<RecuperacionDisco> listarDiscos() {
        return discoDAO.listar();
    }

    public List<RecuperacionMemoria> listarMemorias() {
        return memoriaDAO.listar();
    }

    public void guardar(OrdenRecuperacion orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }

        String codigoSolicitante = orden.getSolicitante();

        if (contarOrdenesActivasSolicitante(codigoSolicitante) >= MAX_ORDENES_POR_SOLICITANTE) {
            throw new IllegalStateException(
                    "El solicitante ya alcanzó el máximo de " + MAX_ORDENES_POR_SOLICITANTE + " solicitudes activas (sin contar finalizadas)."
            );
        }

        if (orden instanceof RecuperacionDisco disco) {
            if (contarTotalDiscosActivos() >= MAX_GLOBAL_DISCO_ACTIVAS) {
                throw new IllegalStateException(
                        "Capacidad máxima alcanzada: no pueden existir más de " + MAX_GLOBAL_DISCO_ACTIVAS + " solicitudes de disco activas."
                );
            }
            discoDAO.guardar(disco);
        } else if (orden instanceof RecuperacionMemoria memoria) {
            if (contarTotalMemoriasActivas() >= MAX_GLOBAL_MEMORIA_ACTIVAS) {
                throw new IllegalStateException(
                        "Capacidad máxima alcanzada: no pueden existir más de " + MAX_GLOBAL_MEMORIA_ACTIVAS + " solicitudes de memoria activas."
                );
            }
            memoriaDAO.guardar(memoria);
        } else {
            throw new IllegalArgumentException("Tipo de orden no soportado: " + orden.getClass().getSimpleName());
        }
    }

    public void actualizar(OrdenRecuperacion orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }

        if (orden instanceof RecuperacionDisco disco) {
            discoDAO.actualizar(disco);
        } else if (orden instanceof RecuperacionMemoria memoria) {
            memoriaDAO.actualizar(memoria);
        } else {
            throw new IllegalArgumentException("Tipo de orden no soportado: " + orden.getClass().getSimpleName());
        }
    }

    public void eliminar(OrdenRecuperacion orden) {
        if (orden == null) {
            throw new IllegalArgumentException("La orden no puede ser nula.");
        }

        if (orden instanceof RecuperacionDisco disco) {
            discoDAO.eliminar(disco);
        } else if (orden instanceof RecuperacionMemoria memoria) {
            memoriaDAO.eliminar(memoria);
        } else {
            throw new IllegalArgumentException("Tipo de orden no soportado: " + orden.getClass().getSimpleName());
        }
    }

    public List<OrdenRecuperacion> buscar(String criterio) {
        List<OrdenRecuperacion> resultados = new ArrayList<>();
        resultados.addAll(discoDAO.buscar(criterio));
        resultados.addAll(memoriaDAO.buscar(criterio));
        resultados.sort(Comparator.comparing(
                OrdenRecuperacion::getCodigo,
                Comparator.nullsLast(String::compareToIgnoreCase)
        ));
        return resultados;
    }


    public boolean existeSolicitante(String codigo, String nombre, String correo) {
        return solicitanteDAO.listarTodos().stream().anyMatch(s ->
                (codigo != null && codigo.equalsIgnoreCase(s.getCodigo())) ||
                        (nombre != null && correo != null
                                && nombre.trim().equalsIgnoreCase(s.getNombre().trim())
                                && correo.trim().equalsIgnoreCase(s.getCorreo().trim()))
        );
    }

    public int contarOrdenesDisco(String codigoSolicitante) {
        if (codigoSolicitante == null || codigoSolicitante.isBlank()) {
            return 0;
        }
        return (int) discoDAO.listar().stream()
                .filter(o -> codigoSolicitante.equalsIgnoreCase(o.getSolicitante()))
                .filter(o -> !"Finalizada".equalsIgnoreCase(o.getEstado()))
                .count();
    }

    public int contarOrdenesMemoria(String codigoSolicitante) {
        if (codigoSolicitante == null || codigoSolicitante.isBlank()) {
            return 0;
        }
        return (int) memoriaDAO.listar().stream()
                .filter(o -> codigoSolicitante.equalsIgnoreCase(o.getSolicitante()))
                .filter(o -> !"Finalizada".equalsIgnoreCase(o.getEstado()))
                .count();
    }

    public int contarOrdenesActivasSolicitante(String codigoSolicitante) {
        return contarOrdenesDisco(codigoSolicitante) + contarOrdenesMemoria(codigoSolicitante);
    }

    public boolean aplicaDescuento(String codigoSolicitante) {
        int totalOrdenes = contarOrdenesDisco(codigoSolicitante) + contarOrdenesMemoria(codigoSolicitante);
        return totalOrdenes >= ORDENES_PARA_DESCUENTO;
    }


    public double calcularValorFinal(OrdenRecuperacion orden) {
        if (orden == null) {
            return 0.0;
        }

        double valorTotal = orden.calcularValor();
        if (aplicaDescuento(orden.getSolicitante())) {
            return valorTotal * (1.0 - PORCENTAJE_DESCUENTO);
        }
        return valorTotal;
    }

    public String obtenerProximoCodigoOrden() {
        int maxNum = listarTodas().stream()
                .map(OrdenRecuperacion::getCodigo)
                .filter(c -> c != null && c.matches("^REC-[0-9]{4}$"))
                .mapToInt(c -> Integer.parseInt(c.substring(4)))
                .max()
                .orElse(0);

        if (maxNum >= 9999) {
            throw new IllegalStateException("Se alcanzó el límite máximo de códigos REC-9999.");
        }

        return String.format("REC-%04d", maxNum + 1);
    }

    public int contarTotalDiscosActivos() {
        return (int) discoDAO.listar().stream()
                .filter(o -> !"Finalizada".equalsIgnoreCase(o.getEstado()))
                .count();
    }

    public int contarTotalMemoriasActivas() {
        return (int) memoriaDAO.listar().stream()
                .filter(o -> !"Finalizada".equalsIgnoreCase(o.getEstado()))
                .count();
    }

    // --- Solicitantes ---

    public List<Solicitante> listarSolicitantes() {
        return solicitanteDAO.listarTodos();
    }

    public void guardarSolicitante(Solicitante solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("El solicitante no puede ser nulo.");
        }
        if (existeSolicitante(solicitante.getCodigo(), solicitante.getNombre(), solicitante.getCorreo())) {
            throw new IllegalStateException(
                    "Ya existe un solicitante registrado con ese código o con el mismo nombre y correo."
            );
        }
        solicitanteDAO.guardar(solicitante);
    }

    public List<Solicitante> buscarSolicitantes(String nombre) {
        return solicitanteDAO.buscarPorNombre(nombre);
    }
}

