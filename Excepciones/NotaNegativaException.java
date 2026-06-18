package Excepciones;

/** Excepción personalizada para impedir el ingreso de notas negativas. */
public class NotaNegativaException extends Exception {

    public NotaNegativaException(String mensaje) {
        super(mensaje);
    }
}
