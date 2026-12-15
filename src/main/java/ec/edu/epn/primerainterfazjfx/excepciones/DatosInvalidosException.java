package ec.edu.epn.primerainterfazjfx.excepciones;

public class DatosInvalidosException extends RuntimeException {
    public DatosInvalidosException(String mensaje) {
        super(mensaje);
    }
}
