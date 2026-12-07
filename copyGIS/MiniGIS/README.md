# MiniGIS: Geographic Layer and Feature Manager

A console application that organizes geographic data the way a basic GIS does:
layers contain point, line and polygon features, and the program measures them.

## Build and run

Requires a JDK (11 or later).

```bash
cd MiniGIS
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out minigis.app.MiniGIS
```

On Windows (PowerShell): `javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName`

Try the sample: menu option **11**, then type `data/sample_layer.txt`.

## Features

| Menu | Action |
|------|--------|
| 1 | Create a layer |
| 3 / 4 / 5 | Add a point / line / polygon (coordinates as `longitude latitude`) |
| 6 | List the features of a layer |
| 7 | Compute the length of a line and the area of a polygon |
| 8 | Search a feature by name (partial, case-insensitive) or by ID |
| 9 | Layer statistics: number of features, total length, total area |
| 10 / 11 | Save / load a layer to / from a text file |

## Project structure

```
src/minigis/
  app/        MiniGIS (main), ConsoleApp (menu and input handling)
  model/      Point2D, Measurable, Feature (abstract),
              PointFeature, LineFeature, PolygonFeature, Layer, Units
  io/         LayerFileManager (save / load)
  exception/  GisException and its subclasses
```

## Java concepts used

- **Classes, constructors, encapsulation**: `Point2D` is immutable and validates its range.
- **Static members**: `Feature` ID counter, `Point2D.EARTH_RADIUS_M`, `Units` helpers.
- **Packages**: `app`, `model`, `io`, `exception`.
- **Association**: a `Layer` has many `Feature`s.
- **Inheritance and polymorphism**: `Feature` is abstract; `length()`, `area()` and `describe()` are overridden by each subclass.
- **Interface**: `Measurable` (implemented by `Feature`).
- **Collections**: `LinkedHashMap` (ID lookup, insertion order), `ArrayList`, unmodifiable views.
- **Exceptions**: checked `GisException` hierarchy (invalid coordinates, duplicate ID, feature not found, file errors).
- **Files**: `java.nio.file` text I/O.

## Measurement method

- Coordinates are WGS84 longitude/latitude in decimal degrees.
- **Length**: haversine great-circle distance between consecutive vertices (metres). For a polygon, `length()` is its perimeter.
- **Area**: the polygon is projected onto a local plane centred on its vertices, then the shoelace formula is applied (m2). Accurate for parcels and districts, not for continent-sized shapes.
- **Total length** in the layer statistics is the sum of line lengths and polygon perimeters.

## File format

```
# comment
LAYER;Demo
POINT;F-0001;Well A;10.17,36.80
LINE;F-0002;Main Road;10.10,36.80 10.20,36.80
POLYGON;F-0004;Parcel 12;10.10,36.80 10.11,36.80 10.11,36.81 10.10,36.81
```

One feature per line: `TYPE;ID;NAME;COORDINATES`, vertices separated by spaces, each as `lon,lat`.
Names cannot contain `;`.

## Ideas for next versions

- Delete / rename features, and remove layers
- Unit tests (JUnit) for distance, area and file round trips
- Bounding box and centroid of a feature
- Export to GeoJSON or CSV
