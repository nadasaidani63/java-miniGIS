package minigis.model;

import java.util.Locale;

import minigis.exception.InvalidCoordinateException;

/**
 * An immutable geographic position (longitude, latitude) in decimal degrees (WGS84).
 */
public final class Point2D {

    /** Mean Earth radius in metres (shared by all distance and area computations). */
    public static final double EARTH_RADIUS_M = 6_371_008.8;

    private final double longitude;
    private final double latitude;

    public Point2D(double longitude, double latitude) throws InvalidCoordinateException {
        if (Double.isNaN(longitude) || longitude < -180.0 || longitude > 180.0) {
            throw new InvalidCoordinateException(
                    "Longitude must be between -180 and 180 (got " + longitude + ").");
        }
        if (Double.isNaN(latitude) || latitude < -90.0 || latitude > 90.0) {
            throw new InvalidCoordinateException(
                    "Latitude must be between -90 and 90 (got " + latitude + ").");
        }
        this.longitude = longitude;
        this.latitude = latitude;
    }

    /**
     * Parses "lon lat" or "lon,lat" (extra spaces allowed).
     */
    public static Point2D parse(String text) throws InvalidCoordinateException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidCoordinateException("Empty coordinate. Expected: longitude latitude.");
        }
        String[] parts = text.trim().split("[,\\s]+");
        if (parts.length != 2) {
            throw new InvalidCoordinateException(
                    "Invalid coordinate '" + text.trim() + "'. Expected: longitude latitude.");
        }
        try {
            return new Point2D(Double.parseDouble(parts[0]), Double.parseDouble(parts[1]));
        } catch (NumberFormatException e) {
            throw new InvalidCoordinateException(
                    "Coordinates must be numbers: '" + text.trim() + "'.");
        }
    }

    public double getLongitude() {
        return longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    /** Great-circle distance to another point, in metres (haversine formula). */
    public double distanceTo(Point2D other) {
        double phi1 = Math.toRadians(latitude);
        double phi2 = Math.toRadians(other.latitude);
        double dPhi = phi2 - phi1;
        double dLambda = Math.toRadians(other.longitude - longitude);
        double a = Math.pow(Math.sin(dPhi / 2), 2)
                + Math.cos(phi1) * Math.cos(phi2) * Math.pow(Math.sin(dLambda / 2), 2);
        return 2 * EARTH_RADIUS_M * Math.asin(Math.min(1.0, Math.sqrt(a)));
    }

    /** Compact "lon,lat" form used in layer files. */
    public String toFileString() {
        return longitude + "," + latitude;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Point2D)) {
            return false;
        }
        Point2D p = (Point2D) o;
        return Double.compare(longitude, p.longitude) == 0
                && Double.compare(latitude, p.latitude) == 0;
    }

    @Override
    public int hashCode() {
        return 31 * Double.hashCode(longitude) + Double.hashCode(latitude);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "(%.6f, %.6f)", longitude, latitude);
    }
}
