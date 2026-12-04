package cl.duoc.tecnorescate.model;

public final class RecuperacionDisco extends OrdenRecuperacion implements Resumible{
    private int gigabyte;
    private boolean prioridad;

    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos, String estado, int solicitante, int gigabyte, boolean prioridad) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        this.gigabyte = gigabyte;
        this.prioridad = prioridad;
    }

    public int getGigabyte() {
        return gigabyte;
    }

    public void setGigabyte(int gigabyte) {
        this.gigabyte = gigabyte;
    }

    public boolean isPrioridad() {
        return prioridad;
    }

    public void setPrioridad(boolean prioridad) {
        this.prioridad = prioridad;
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
