package minigis.exception;

/** Thrown when a longitude/latitude pair is out of range or cannot be parsed. */
public class InvalidCoordinateException extends GisException {
    private static final long serialVersionUID = 1L;

    public InvalidCoordinateException(String message) {
        super(message);
    }
}
