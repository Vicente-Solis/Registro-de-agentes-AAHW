package cl.duoc.agencia_ahhw.dao;

public class PersistenciaException extends Exception {
    //profe si ve esto no me pegue si ok gracias :v
    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
