package minigis.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import minigis.exception.InvalidDataException;

/**
 * Abstract base class of every map feature: it owns the unique ID and the name,
 * and forces subclasses to say how they are measured and stored.
 */
public abstract class Feature implements Measurable {

    /** Counter used to generate IDs such as F-0001 (shared by all features). */
    private static int idCounter = 0;

    private final String id;
    private String name;

    /** Creates a feature with an automatically generated ID. */
    protected Feature(String name) throws InvalidDataException {
        this(nextId(), name);
    }

    /** Creates a feature with a given ID (used when loading files). */
    protected Feature(String id, String name) throws InvalidDataException {
        this.id = requireText(id, "Feature ID");
        this.name = requireText(name, "Feature name");
        registerId(this.id);
    }

    private static synchronized String nextId() {
        idCounter++;
        return String.format(Locale.ROOT, "F-%04d", idCounter);
    }

    /** Keeps the generator ahead of IDs loaded from a file, so new IDs never collide. */
    private static synchronized void registerId(String id) {
        if (id.matches("F-\\d{1,9}")) {
            int n = Integer.parseInt(id.substring(2));
            if (n > idCounter) {
                idCounter = n;
            }
        }
    }

    /** Trims a text and rejects empty values or characters that would break the file format. */
    public static String requireText(String value, String label) throws InvalidDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(label + " cannot be empty.");
        }
        String text = value.trim();
        if (text.indexOf(';') >= 0 || text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) {
            throw new InvalidDataException(label + " cannot contain ';' or line breaks.");
        }
        return text;
    }

    /** Validates a vertex list and returns an unmodifiable defensive copy. */
    protected static List<Point2D> copyVertices(List<Point2D> vertices, int minimum, String label)
            throws InvalidDataException {
        if (vertices == null || vertices.size() < minimum) {
            throw new InvalidDataException(label + " needs at least " + minimum + " vertices.");
        }
        for (Point2D p : vertices) {
            if (p == null) {
                throw new InvalidDataException("A vertex cannot be null.");
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(vertices));
    }

    protected static String joinVertices(List<Point2D> vertices) {
        StringBuilder sb = new StringBuilder();
        for (Point2D p : vertices) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(p.toFileString());
        }
        return sb.toString();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) throws InvalidDataException {
        this.name = requireText(name, "Feature name");
    }

    /** "Point", "Line" or "Polygon". */
    public abstract String getType();

    /** One-line description of the geometry and its measurements. */
    public abstract String describe();

    /** Coordinates in file format: "lon,lat" pairs separated by spaces. */
    protected abstract String coordinatesToFileString();

    /** One line of a layer file: TYPE;ID;NAME;COORDINATES. */
    public String toRecord() {
        return getType().toUpperCase(Locale.ROOT) + ";" + id + ";" + name + ";" + coordinatesToFileString();
    }

    @Override
    public String toString() {
        return "[" + id + "] " + getType() + " \"" + name + "\"";
    }
}
