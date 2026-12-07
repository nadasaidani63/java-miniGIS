package minigis.model;

/** Anything that can report a length and an area (both in SI units: m and m2). */
public interface Measurable {

    /** Length in metres (for polygons: the perimeter). */
    double length();

    /** Area in square metres (0 for points and lines). */
    double area();
}
