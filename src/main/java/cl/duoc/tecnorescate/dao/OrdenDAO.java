package cl.duoc.tecnorescate.dao;


import cl.duoc.tecnorescate.model.OrdenRecuperacion;

import java.util.List;

public interface OrdenDAO <T>{
    List<T> listar();

    void guardar(T orden);

    void actualizar(T orden);

    void eliminar(T orden);

    List<T> buscar(String criterio);
}
