package uno.exception;

public class UnoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public UnoException(String message) {
        super(message);
    }

    public UnoException(String message, Throwable cause) {
        super(message, cause);
    }
}
