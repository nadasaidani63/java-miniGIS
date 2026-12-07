package minigis.io;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import minigis.exception.GisException;
import minigis.exception.InvalidDataException;
import minigis.exception.LayerFileException;
import minigis.model.Feature;
import minigis.model.Layer;
import minigis.model.LineFeature;
import minigis.model.Point2D;
import minigis.model.PointFeature;
import minigis.model.PolygonFeature;

/**
 * Saves and loads a layer as a plain text file.
 *
 * <pre>
 * # comment
 * LAYER;Roads
 * POINT;F-0001;Well A;10.17,36.80
 * LINE;F-0002;Main Road;10.10,36.80 10.20,36.80
 * POLYGON;F-0003;Parcel 12;10.10,36.80 10.11,36.80 10.11,36.81
 * </pre>
 */
public final class LayerFileManager {

    private LayerFileManager() {
    }

    public static void save(Layer layer, Path path) throws LayerFileException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("# MiniGIS layer file");
            writer.newLine();
            writer.write("LAYER;" + layer.getName());
            writer.newLine();
            for (Feature feature : layer.getFeatures()) {
                writer.write(feature.toRecord());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new LayerFileException("Cannot write '" + path + "': " + e.getMessage(), e);
        }
    }

    public static Layer load(Path path) throws LayerFileException {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new LayerFileException("Cannot read '" + path + "': " + e.getMessage(), e);
        }

        Layer layer = null;
        int lineNumber = 0;
        for (String raw : lines) {
            lineNumber++;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            try {
                String[] parts = line.split(";", 4);
                String type = parts[0].trim().toUpperCase(Locale.ROOT);
                if (type.equals("LAYER")) {
                    if (layer != null) {
                        throw new InvalidDataException("Duplicate LAYER header.");
                    }
                    if (parts.length != 2) {
                        throw new InvalidDataException("Expected LAYER;NAME.");
                    }
                    layer = new Layer(parts[1]);
                } else {
                    if (layer == null) {
                        throw new InvalidDataException("A feature appears before the LAYER header.");
                    }
                    if (parts.length != 4) {
                        throw new InvalidDataException("Expected TYPE;ID;NAME;COORDINATES.");
                    }
                    layer.add(parseFeature(type, parts[1], parts[2], parts[3]));
                }
            } catch (GisException e) {
                throw new LayerFileException("Line " + lineNumber + ": " + e.getMessage(), e);
            }
        }
        if (layer == null) {
            throw new LayerFileException("No LAYER header found in '" + path + "'.");
        }
        return layer;
    }

    private static Feature parseFeature(String type, String id, String name, String coordinates)
            throws GisException {
        List<Point2D> points = parsePoints(coordinates);
        switch (type) {
            case "POINT":
                if (points.size() != 1) {
                    throw new InvalidDataException("A POINT needs exactly one coordinate pair.");
                }
                return new PointFeature(id, name, points.get(0));
            case "LINE":
                return new LineFeature(id, name, points);
            case "POLYGON":
                return new PolygonFeature(id, name, points);
            default:
                throw new InvalidDataException("Unknown feature type '" + type + "'.");
        }
    }

    private static List<Point2D> parsePoints(String coordinates) throws GisException {
        String text = coordinates.trim();
        if (text.isEmpty()) {
            throw new InvalidDataException("Missing coordinates.");
        }
        List<Point2D> points = new ArrayList<>();
        for (String token : text.split("\\s+")) {
            points.add(Point2D.parse(token));
        }
        return points;
    }
}
