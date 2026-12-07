package minigis.model;

import minigis.exception.InvalidDataException;

/** A feature made of a single position, e.g. a well. */
public class PointFeature extends Feature {

    private final Point2D location;

    public PointFeature(String name, Point2D location) throws InvalidDataException {
        super(name);
        this.location = requireLocation(location);
    }

    public PointFeature(String id, String name, Point2D location) throws InvalidDataException {
        super(id, name);
        this.location = requireLocation(location);
    }

    private static Point2D requireLocation(Point2D location) throws InvalidDataException {
        if (location == null) {
            throw new InvalidDataException("A point needs a location.");
        }
        return location;
    }

    public Point2D getLocation() {
        return location;
    }

    @Override
    public String getType() {
        return "Point";
    }

    @Override
    public double length() {
        return 0.0;
    }

    @Override
    public double area() {
        return 0.0;
    }

    @Override
    public String describe() {
        return "location " + location;
    }

    @Override
    protected String coordinatesToFileString() {
        return location.toFileString();
    }
}
