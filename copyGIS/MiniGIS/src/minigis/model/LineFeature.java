package minigis.model;

import java.util.List;
import java.util.Locale;

import minigis.exception.InvalidDataException;

/** A feature made of an ordered chain of at least two vertices, e.g. a road. */
public class LineFeature extends Feature {

    public static final int MIN_VERTICES = 2;

    private final List<Point2D> vertices;

    public LineFeature(String name, List<Point2D> vertices) throws InvalidDataException {
        super(name);
        this.vertices = copyVertices(vertices, MIN_VERTICES, "A line");
    }

    public LineFeature(String id, String name, List<Point2D> vertices) throws InvalidDataException {
        super(id, name);
        this.vertices = copyVertices(vertices, MIN_VERTICES, "A line");
    }

    public List<Point2D> getVertices() {
        return vertices;
    }

    @Override
    public String getType() {
        return "Line";
    }

    /** Sum of the great-circle distances between consecutive vertices. */
    @Override
    public double length() {
        double total = 0.0;
        for (int i = 0; i < vertices.size() - 1; i++) {
            total += vertices.get(i).distanceTo(vertices.get(i + 1));
        }
        return total;
    }

    @Override
    public double area() {
        return 0.0;
    }

    @Override
    public String describe() {
        return String.format(Locale.ROOT, "%d vertices, length %s", vertices.size(), Units.length(length()));
    }

    @Override
    protected String coordinatesToFileString() {
        return joinVertices(vertices);
    }
}
