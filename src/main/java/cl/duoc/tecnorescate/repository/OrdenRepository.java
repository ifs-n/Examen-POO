package cl.duoc.tecnorescate.repository;

import cl.duoc.tecnorescate.dao.RecuperacionDiscoDAO;
import cl.duoc.tecnorescate.dao.RecuperacionMemoriaDAO;
import cl.duoc.tecnorescate.model.OrdenRecuperacion;
import cl.duoc.tecnorescate.model.RecuperacionDisco;
import cl.duoc.tecnorescate.model.RecuperacionMemoria;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrdenRepository {
    private final RecuperacionDiscoDAO discoDAO;
    private final RecuperacionMemoriaDAO memoriaDAO;

    public OrdenRepository() {
        this.discoDAO = new RecuperacionDiscoDAO();
        this.memoriaDAO = new RecuperacionMemoriaDAO();
    }

    // Permite inyectar DAOs si en algún momento quieres mockear o reutilizar instancias
    public OrdenRepository(RecuperacionDiscoDAO discoDAO, RecuperacionMemoriaDAO memoriaDAO) {
        this.discoDAO = discoDAO;
        this.memoriaDAO = memoriaDAO;
    }

    public List<OrdenRecuperacion> listarTodas() {
        List<OrdenRecuperacion> todas = new ArrayList<>();
        todas.addAll(discoDAO.listar());
        todas.addAll(memoriaDAO.listar());

        // otra cosa que no nos enseñaron 😩😩😩😩🥶🥶🥶💀💀🫪🫪🫪
        todas.sort(Comparator.comparing(OrdenRecuperacion::getCodigo));
        return todas;
    }

    public List<RecuperacionDisco> listarDiscos() {
        return discoDAO.listar();
    }

    public List<RecuperacionMemoria> listarMemorias() {
        return memoriaDAO.listar();
    }

    public void guardar(OrdenRecuperacion orden) {
        if (orden instanceof RecuperacionDisco disco) {
            discoDAO.guardar(disco);
        } else if (orden instanceof RecuperacionMemoria memoria) {
            memoriaDAO.guardar(memoria);
        } else {
            throw new IllegalArgumentException("Tipo de orden no soportado: " + orden.getClass().getSimpleName());
        }
    }

    public void actualizar(OrdenRecuperacion orden) {
        if (orden instanceof RecuperacionDisco disco) {
            discoDAO.actualizar(disco);
        } else if (orden instanceof RecuperacionMemoria memoria) {
            memoriaDAO.actualizar(memoria);
        } else {
            throw new IllegalArgumentException("Tipo de orden no soportado: " + orden.getClass().getSimpleName());
        }
    }

    public void eliminar(OrdenRecuperacion orden) {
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
        resultados.sort(Comparator.comparing(OrdenRecuperacion::getCodigo));
        return resultados;
    }
}

