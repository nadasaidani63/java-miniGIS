package minigis.app;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

import minigis.exception.GisException;
import minigis.exception.InvalidCoordinateException;
import minigis.exception.InvalidDataException;
import minigis.io.LayerFileManager;
import minigis.model.Feature;
import minigis.model.Layer;
import minigis.model.LineFeature;
import minigis.model.Point2D;
import minigis.model.PointFeature;
import minigis.model.PolygonFeature;
import minigis.model.Units;

/** Text menu that drives the MiniGIS model. */
public class ConsoleApp {

    private final Scanner in = new Scanner(System.in);
    /** Layers keyed by lower-case name, in creation order. */
    private final Map<String, Layer> layers = new LinkedHashMap<>();

    public void run() {
        System.out.println("MiniGIS - Geographic Layer and Feature Manager");
        boolean running = true;
        try {
            while (running) {
                printMenu();
                String choice = ask("Choice: ");
                try {
                    running = handle(choice);
                } catch (GisException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println(); // input stream closed
        }
        System.out.println("Goodbye.");
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== MENU =====");
        System.out.println(" 1. Create a layer");
        System.out.println(" 2. List layers");
        System.out.println(" 3. Add a point");
        System.out.println(" 4. Add a line");
        System.out.println(" 5. Add a polygon");
        System.out.println(" 6. List the features of a layer");
        System.out.println(" 7. Measure a feature (length / area)");
        System.out.println(" 8. Search a feature (name or ID)");
        System.out.println(" 9. Layer statistics");
        System.out.println("10. Save a layer to a file");
        System.out.println("11. Load a layer from a file");
        System.out.println(" 0. Exit");
    }

    /** Runs one menu action. Returns false when the user chooses to exit. */
    private boolean handle(String choice) throws GisException {
        switch (choice) {
            case "1":
                createLayer();
                break;
            case "2":
                listLayers();
                break;
            case "3":
                addPoint();
                break;
            case "4":
                addLine();
                break;
            case "5":
                addPolygon();
                break;
            case "6":
                listFeatures();
                break;
            case "7":
                measureFeature();
                break;
            case "8":
                searchFeature();
                break;
            case "9":
                showStatistics();
                break;
            case "10":
                saveLayer();
                break;
            case "11":
                loadLayer();
                break;
            case "0":
                return false;
            default:
                System.out.println("Unknown choice '" + choice + "'.");
        }
        return true;
    }

    // ------------------------------------------------------------------ layers

    private void createLayer() throws GisException {
        String name = Feature.requireText(ask("Layer name: "), "Layer name");
        if (layers.containsKey(key(name))) {
            throw new InvalidDataException("A layer named '" + name + "' already exists.");
        }
        layers.put(key(name), new Layer(name));
        System.out.println("Layer '" + name + "' created.");
    }

    private void listLayers() {
        if (layers.isEmpty()) {
            System.out.println("No layers yet.");
            return;
        }
        int i = 1;
        for (Layer layer : layers.values()) {
            System.out.println(" " + i++ + ". " + layer);
        }
    }

    /** Shows the layers and asks the user to pick one by name or number. */
    private Layer pickLayer() throws InvalidDataException {
        if (layers.isEmpty()) {
            throw new InvalidDataException("No layers yet. Create or load one first.");
        }
        listLayers();
        String input = ask("Layer (name or number): ");
        try {
            int index = Integer.parseInt(input);
            List<Layer> list = new ArrayList<>(layers.values());
            if (index >= 1 && index <= list.size()) {
                return list.get(index - 1);
            }
        } catch (NumberFormatException e) {
            // not a number: fall through and treat it as a name
        }
        Layer layer = layers.get(key(input));
        if (layer == null) {
            throw new InvalidDataException("No layer named '" + input + "'.");
        }
        return layer;
    }

    // ---------------------------------------------------------------- features

    private void addPoint() throws GisException {
        Layer layer = pickLayer();
        String name = askName();
        Point2D location = askPoint("Location (longitude latitude): ");
        Feature feature = new PointFeature(name, location);
        layer.add(feature);
        System.out.println("Added " + feature + ".");
    }

    private void addLine() throws GisException {
        Layer layer = pickLayer();
        String name = askName();
        List<Point2D> vertices = askVertices(LineFeature.MIN_VERTICES);
        Feature feature = new LineFeature(name, vertices);
        layer.add(feature);
        System.out.println("Added " + feature + " - " + feature.describe());
    }

    private void addPolygon() throws GisException {
        Layer layer = pickLayer();
        String name = askName();
        System.out.println("Do not repeat the first vertex: the polygon is closed automatically.");
        List<Point2D> vertices = askVertices(PolygonFeature.MIN_VERTICES);
        Feature feature = new PolygonFeature(name, vertices);
        layer.add(feature);
        System.out.println("Added " + feature + " - " + feature.describe());
    }

    private void listFeatures() throws GisException {
        Layer layer = pickLayer();
        if (layer.size() == 0) {
            System.out.println("Layer '" + layer.getName() + "' is empty.");
            return;
        }
        for (Feature f : layer.getFeatures()) {
            System.out.println(" " + f + " - " + f.describe());
        }
    }

    private void measureFeature() throws GisException {
        Layer layer = pickLayer();
        Feature f = layer.findById(ask("Feature ID: "));
        System.out.println(f);
        System.out.println("  " + f.describe());
        System.out.println("  Length: " + Units.length(f.length()));
        System.out.println("  Area  : " + Units.area(f.area()));
    }

    private void searchFeature() throws GisException {
        Layer layer = pickLayer();
        String query = ask("Name or ID to search: ");
        List<Feature> found = layer.search(query);
        if (found.isEmpty()) {
            System.out.println("No feature matches '" + query + "'.");
            return;
        }
        System.out.println(found.size() + " feature(s) found:");
        for (Feature f : found) {
            System.out.println(" " + f + " - " + f.describe());
        }
    }

    private void showStatistics() throws GisException {
        Layer layer = pickLayer();
        System.out.println("Layer '" + layer.getName() + "'");
        System.out.println("  Features     : " + layer.size() + " ("
                + layer.countOf("Point") + " points, "
                + layer.countOf("Line") + " lines, "
                + layer.countOf("Polygon") + " polygons)");
        System.out.println("  Total length : " + Units.length(layer.totalLength())
                + "  (lines + polygon perimeters)");
        System.out.println("  Total area   : " + Units.area(layer.totalArea()));
    }

    // ------------------------------------------------------------------- files

    private void saveLayer() throws GisException {
        Layer layer = pickLayer();
        String defaultFile = layer.getName().replaceAll("[^A-Za-z0-9_-]", "_") + ".txt";
        String file = ask("File name (Enter = " + defaultFile + "): ");
        if (file.isEmpty()) {
            file = defaultFile;
        }
        LayerFileManager.save(layer, Paths.get(file));
        System.out.println("Layer '" + layer.getName() + "' saved to " + file + ".");
    }

    private void loadLayer() throws GisException {
        String file = ask("File to load: ");
        Layer layer = LayerFileManager.load(Paths.get(file));
        if (layers.containsKey(key(layer.getName()))) {
            String answer = ask("A layer named '" + layer.getName() + "' already exists. Replace it? (y/n): ");
            if (!answer.equalsIgnoreCase("y")) {
                System.out.println("Load cancelled.");
                return;
            }
        }
        layers.put(key(layer.getName()), layer);
        System.out.println("Loaded " + layer + ".");
    }

    // ------------------------------------------------------------------- input

    private String ask(String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private String key(String text) {
        return text.trim().toLowerCase(Locale.ROOT);
    }

    private String askName() {
        while (true) {
            try {
                return Feature.requireText(ask("Feature name: "), "Feature name");
            } catch (InvalidDataException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private Point2D askPoint(String prompt) {
        while (true) {
            try {
                return Point2D.parse(ask(prompt));
            } catch (InvalidCoordinateException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    /** Reads vertices one per line; an empty line finishes once the minimum is reached. */
    private List<Point2D> askVertices(int minimum) {
        List<Point2D> vertices = new ArrayList<>();
        while (true) {
            String line = ask("Vertex " + (vertices.size() + 1)
                    + " (longitude latitude, Enter to finish): ");
            if (line.isEmpty()) {
                if (vertices.size() >= minimum) {
                    return vertices;
                }
                System.out.println("At least " + minimum + " vertices are required.");
                continue;
            }
            try {
                vertices.add(Point2D.parse(line));
            } catch (InvalidCoordinateException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
