package uno.exception;

public class GameStalledException extends UnoException {

    private static final long serialVersionUID = 1L;

    public GameStalledException(String message) {
        super(message);
    }
}