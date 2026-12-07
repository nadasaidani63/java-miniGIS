package minigis.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import minigis.exception.DuplicateFeatureException;
import minigis.exception.FeatureNotFoundException;
import minigis.exception.InvalidDataException;

/** A named collection of features (a layer "has many" features). */
public class Layer {

    private final String name;
    /** Insertion-ordered, keyed by lower-case ID for fast, case-insensitive lookup. */
    private final Map<String, Feature> features = new LinkedHashMap<>();

    public Layer(String name) throws InvalidDataException {
        this.name = Feature.requireText(name, "Layer name");
    }

    public String getName() {
        return name;
    }

    public int size() {
        return features.size();
    }

    public Collection<Feature> getFeatures() {
        return Collections.unmodifiableCollection(features.values());
    }

    public void add(Feature feature) throws DuplicateFeatureException {
        String key = key(feature.getId());
        if (features.containsKey(key)) {
            throw new DuplicateFeatureException(
                    "A feature with ID '" + feature.getId() + "' already exists in layer '" + name + "'.");
        }
        features.put(key, feature);
    }

    public Feature findById(String id) throws FeatureNotFoundException {
        Feature feature = id == null ? null : features.get(key(id));
        if (feature == null) {
            throw new FeatureNotFoundException("No feature with ID '" + id + "' in layer '" + name + "'.");
        }
        return feature;
    }

    /** Features whose ID equals the query, or whose name contains it (case-insensitive). */
    public List<Feature> search(String query) {
        List<Feature> result = new ArrayList<>();
        String q = key(query);
        if (q.isEmpty()) {
            return result;
        }
        for (Feature f : features.values()) {
            if (key(f.getId()).equals(q) || key(f.getName()).contains(q)) {
                result.add(f);
            }
        }
        return result;
    }

    /** Number of features of a given type ("Point", "Line" or "Polygon"). */
    public int countOf(String type) {
        int count = 0;
        for (Feature f : features.values()) {
            if (f.getType().equalsIgnoreCase(type)) {
                count++;
            }
        }
        return count;
    }

    /** Sum of feature lengths in metres (lines, plus polygon perimeters). */
    public double totalLength() {
        double total = 0.0;
        for (Feature f : features.values()) {
            total += f.length();
        }
        return total;
    }

    /** Sum of feature areas in square metres. */
    public double totalArea() {
        double total = 0.0;
        for (Feature f : features.values()) {
            total += f.area();
        }
        return total;
    }

    private static String key(String text) {
        return text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "Layer '" + name + "' (" + features.size() + " features)";
    }
}
