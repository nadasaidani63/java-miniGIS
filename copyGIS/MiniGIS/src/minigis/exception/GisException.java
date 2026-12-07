package minigis.exception;

/** Base class of all MiniGIS checked exceptions. */
public class GisException extends Exception {
    private static final long serialVersionUID = 1L;

    public GisException(String message) {
        super(message);
    }

    public GisException(String message, Throwable cause) {
        super(message, cause);
    }
}
