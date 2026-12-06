package cl.duoc.tecnorescate.model;

public abstract class OrdenRecuperacion {
    private String codigo;
    private String descripcion;
    private int cantidadEquipos;
    private String estado;
    private Solicitante solicitante;

    public OrdenRecuperacion(String codigo, String descripcion, int cantidadEquipos, String estado, Solicitante solicitante) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.cantidadEquipos = cantidadEquipos;
        this.estado = estado;
        this.solicitante = solicitante;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getCantidadEquipos() {
        return cantidadEquipos;
    }

    public void setCantidadEquipos(int cantidadEquipos) {
        this.cantidadEquipos = cantidadEquipos;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Solicitante getSolicitante() {
        return solicitante;
    }

    public void setSolicitante(Solicitante solicitante) {
        this.solicitante = solicitante;
    }

    public abstract double calcularValor();

    public abstract String getTipo();
}

