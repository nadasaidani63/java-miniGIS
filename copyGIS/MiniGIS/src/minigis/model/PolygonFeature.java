package minigis.model;

import java.util.List;
import java.util.Locale;

import minigis.exception.InvalidDataException;

/**
 * A closed area defined by at least three vertices, e.g. a land parcel.
 * The ring is closed implicitly: do not repeat the first vertex at the end.
 */
public class PolygonFeature extends Feature {

    public static final int MIN_VERTICES = 3;

    private final List<Point2D> vertices;

    public PolygonFeature(String name, List<Point2D> vertices) throws InvalidDataException {
        super(name);
        this.vertices = copyVertices(vertices, MIN_VERTICES, "A polygon");
    }

    public PolygonFeature(String id, String name, List<Point2D> vertices) throws InvalidDataException {
        super(id, name);
        this.vertices = copyVertices(vertices, MIN_VERTICES, "A polygon");
    }

    public List<Point2D> getVertices() {
        return vertices;
    }

    @Override
    public String getType() {
        return "Polygon";
    }

    /** Perimeter, including the closing edge from the last vertex back to the first. */
    @Override
    public double length() {
        double total = 0.0;
        int n = vertices.size();
        for (int i = 0; i < n; i++) {
            total += vertices.get(i).distanceTo(vertices.get((i + 1) % n));
        }
        return total;
    }

    /**
     * Area in m2. The vertices are projected onto a local plane centred on the polygon
     * (equirectangular projection) and the shoelace formula is applied.
     * Accurate for parcels and districts; not intended for continent-sized polygons.
     */
    @Override
    public double area() {
        int n = vertices.size();
        double lon0 = 0.0;
        double lat0 = 0.0;
        for (Point2D p : vertices) {
            lon0 += p.getLongitude();
            lat0 += p.getLatitude();
        }
        lon0 /= n;
        lat0 /= n;
        double cosLat0 = Math.cos(Math.toRadians(lat0));

        double[] x = new double[n];
        double[] y = new double[n];
        for (int i = 0; i < n; i++) {
            Point2D p = vertices.get(i);
            x[i] = Point2D.EARTH_RADIUS_M * Math.toRadians(p.getLongitude() - lon0) * cosLat0;
            y[i] = Point2D.EARTH_RADIUS_M * Math.toRadians(p.getLatitude() - lat0);
        }
        double sum = 0.0;
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            sum += x[i] * y[j] - x[j] * y[i];
        }
        return Math.abs(sum) / 2.0;
    }

    @Override
    public String describe() {
        return String.format(Locale.ROOT, "%d vertices, perimeter %s, area %s",
                vertices.size(), Units.length(length()), Units.area(area()));
    }

    @Override
    protected String coordinatesToFileString() {
        return joinVertices(vertices);
    }
}
