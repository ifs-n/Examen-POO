package cl.duoc.tecnorescate.dao;

public class AccesoDatosException extends RuntimeException {
    public AccesoDatosException(String message) {
        super(message);
    }
    public AccesoDatosException(String message, Throwable causa){ super(message, causa); }
}
