package cl.duoc.tecnorescate.model;

public final class RecuperacionMemoria extends OrdenRecuperacion implements Resumible{
    private String medio;
    private boolean entrega;

    public RecuperacionMemoria(String codigo, String descripcion, int cantidadEquipos, String estado, int solicitante, String medio, boolean entrega) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        this.medio = medio;
        this.entrega = entrega;
    }

    public String getMedio() {
        return medio;
    }

    public void setMedio(String medio) {
        this.medio = medio;
    }

    public boolean isEntrega() {
        return entrega;
    }

    public void setEntrega(boolean entrega) {
        this.entrega = entrega;
    }

    @Override
    public double calcularValor() {
        return 0;
    }

    @Override
    public String obtenerResumen() {
        return "";
    }
}
