package it.uniroma2.smashslot.exception;

public class VoucherNonValidoException extends Exception {
    private static final long serialVersionUID = 1L;

    public VoucherNonValidoException(String message) {
        super(message);
    }
}
