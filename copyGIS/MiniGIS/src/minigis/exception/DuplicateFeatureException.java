package minigis.exception;

/** Thrown when a feature ID is already used inside a layer. */
public class DuplicateFeatureException extends GisException {
    private static final long serialVersionUID = 1L;

    public DuplicateFeatureException(String message) {
        super(message);
    }
}
