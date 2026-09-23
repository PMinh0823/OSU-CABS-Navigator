# OSU CABS Navigator

Console milestone: load campus CSV data and find the nearest 3–5 distinct CABS stops for an exact building name. Requires Java 17 or newer; no external dependencies.

Run these commands from the `CABS` directory:

```sh
javac -d bin src/*.java
java -cp bin App
```

Enter a case-sensitive `BLDG_NAME` from `Buildings.csv`, such as `Knowlton Hall`. Leading and trailing input whitespace is ignored. You can also supply the name, result count (default 5), and data directory:

```sh
java -cp bin App "Knowlton Hall" 3
java -cp bin App "Ackerman Rd, 600" 5 ../data
```

The default data directory is `../data`, relative to the working directory. The loader reads:

- `Buildings.csv`: `BLDG_NAME`, `Address`, `Latitude`, `Longitude`.
- `CABS_Stops.csv`: `Descriptio`, `ROUTES`, `longitude`, `latitude`.
- `CABS_Routes.csv`: `route`, `stop_order`, `stop_name`. Stops are resolved by exact name and ordered numerically for each route.

Matching duplicate building/stop names are collapsed. Coordinate differences below 1e-9 degrees are treated as export rounding; conflicting locations are rejected. Building rows missing names or coordinates are skipped and counted at startup. Invalid coordinates, missing required columns, unknown route stops, and duplicate or noncontiguous route orders produce errors.

Distances use the Haversine formula and are printed in meters and miles. They are approximate straight-line distances, not walking distances. Current stop coordinates have roughly three decimal places, which limits accuracy and produces some ties; equal distances sort by stop name.

`src/CsvbuildingsReader.java` handles CSV quoting. `src/CampusData.java` holds the data models, loading, ordered routes, and distance calculation. `src/App.java` provides the console interaction.

Run regression checks from `CABS`:

```sh
javac -d bin src/*.java test/*.java
java -cp bin NavigatorTest
```

Next milestone: single-route navigation using the ordered route stops. Route wraparound and service direction must be modeled explicitly before computing trips. `CABS_Routes.geojson` is not needed for nearest-stop lookup and is not loaded yet. Swing UI comes later.
