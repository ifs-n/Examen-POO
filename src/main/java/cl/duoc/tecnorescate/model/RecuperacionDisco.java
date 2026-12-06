package cl.duoc.tecnorescate.model;

public final class RecuperacionDisco extends OrdenRecuperacion implements Resumible{
    private int gigabyte;
    private boolean prioridad;

    public RecuperacionDisco(String codigo, String descripcion, int cantidadEquipos, String estado, String solicitante, int gigabyte, boolean prioridad) {
        super(codigo, descripcion, cantidadEquipos, estado, solicitante);
        setGigabyte(gigabyte);
        setPrioridad(prioridad);
    }

    public int getGigabyte() {
        return gigabyte;
    }

    public void setGigabyte(int gigabyte) {
        if(gigabyte >= 1 && gigabyte<=500){
            this.gigabyte = gigabyte;
        }else{
            throw new IllegalArgumentException("Cantidad de gigabytes no válida.");
        }
    }

    public boolean isPrioridad() {
        return prioridad;
    }

    public void setPrioridad(boolean prioridad) {
        this.prioridad = prioridad;
    }

    private int obtenerTarifa(){
        if (this.isPrioridad()){
            return 150;
        }
        return 50;
    }
    private String obtenerPrioridad(){
        if (this.isPrioridad()){
            return "Urgente";
        }
        return "Normal";
    }

    @Override
    public double calcularValor() {
        return this.getCantidadEquipos()*this.getGigabyte()*this.obtenerTarifa();
    }

    @Override
    public String getTipo() {
        return "Recuperacion Disco";
    }

    @Override
    public String obtenerResumen() {
        return "Gigabites: "+this.getGigabyte() + ", " +"Prioridad: " + this.obtenerPrioridad();
    }
}
