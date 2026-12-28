package it.uniroma2.smashslot.exception;

// La persistenza non risponde o rifiuta un'operazione.
public class PersistenzaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public PersistenzaException(String message, Throwable cause) {
        super(message, cause);
    }
}