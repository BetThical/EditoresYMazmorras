package usc.etse.editoresymazmorras.exception;

// Falta autenticación o el usuario del JWT no existe -> 401.
public class NoAutenticadoException extends RuntimeException {

    public NoAutenticadoException(String mensaje) {
        super(mensaje);
    }
}
