package minigis.exception;

/** Thrown when a feature ID does not exist in a layer. */
public class FeatureNotFoundException extends GisException {
    private static final long serialVersionUID = 1L;

    public FeatureNotFoundException(String message) {
        super(message);
    }
}
