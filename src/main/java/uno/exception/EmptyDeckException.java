package uno.exception;

public class EmptyDeckException extends UnoException {

    private static final long serialVersionUID = 1L;

    public EmptyDeckException(String message) {
        super(message);
    }
}
