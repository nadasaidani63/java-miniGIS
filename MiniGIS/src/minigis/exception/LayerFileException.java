package minigis.exception;

/** Thrown when a layer file cannot be read, written or parsed. */
public class LayerFileException extends GisException {
    private static final long serialVersionUID = 1L;

    public LayerFileException(String message) {
        super(message);
    }

    public LayerFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
