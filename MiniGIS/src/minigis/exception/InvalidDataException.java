package minigis.exception;

/** Thrown for invalid names, IDs or geometries (e.g. a line with a single vertex). */
public class InvalidDataException extends GisException {
    private static final long serialVersionUID = 1L;

    public InvalidDataException(String message) {
        super(message);
    }
}
