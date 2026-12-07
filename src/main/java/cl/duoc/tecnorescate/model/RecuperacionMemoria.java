package cl.duoc.tecnorescate.model;

import java.util.Locale;

public final class RecuperacionMemoria extends OrdenRecuperacion implements Resumible{
    private String medio;
    private boolean entrega;

    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos, String estado, String solicitante, String medio, boolean entrega) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        setMedio(medio);
        setEntrega(entrega);
    }

    public String getMedio() {
        return medio;
    }

    public void setMedio(String medio) {
        if (medio.trim().equalsIgnoreCase("USB") || medio.trim().equalsIgnoreCase("SD")) {
            this.medio = medio;
        }else {
            throw new IllegalArgumentException("Medio no válido");
        }
    }

    public boolean isEntrega() {
        return entrega;
    }

    public void setEntrega(boolean entrega) {
        this.entrega = entrega;
    }

    // No entiendo porqué no nos enseñaron a usar switch?? 🫪🫪🫪🫪🫪
    private int obternerTarifaMedio(){
        if (medio == null){
            throw new IllegalArgumentException("El medio no puede estar vacío");
        }
        return switch (medio.trim().toUpperCase()){
            case "USB" -> 2000;
            case "SD" -> 3500;
            default -> throw new IllegalArgumentException("medio no válido" + medio);
        };
    }

    private String tipoMedio(){
        if (this.isEntrega()){
            return "Copia física";
        }
        return "Digital";
    }

    @Override
    public double calcularValor() {
        int tarifaMedio = obternerTarifaMedio();
        int recargoEntrega = entrega ? 500 : 0;

        return getCantidadEquipos()*(tarifaMedio+recargoEntrega);
    }

    @Override
    public String getTipo() {
        return "Recuperacion Memoria";
    }

    @Override
    public String obtenerResumen() {

        return "Medio: "+ this.getMedio() + ", "+"Entrega: " + this.tipoMedio();
    }
}
