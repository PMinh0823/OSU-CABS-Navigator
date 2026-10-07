import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class App {
    //function to calculate the distance using two points' coordinates on the earth's surface using the Haversine formula
    public static double distanceInMiles(double lat1, double long1, double lat2, double long2) {
        final double EARTH_RADIUS_MILES = 3959; //wiki: https://en.wikipedia.org/wiki/Earth_radius

        // Convert degrees to radians
        double latitudeDifference = Math.toRadians(lat2 - lat1);
        double longitudeDifference = Math.toRadians(long2 - long1);
        double latitude1 = Math.toRadians(lat1);
        double latitude2 = Math.toRadians(lat2);

        // Haversine formula wiki: https://en.wikipedia.org/wiki/Haversine_formula
        double a = Math.pow(Math.sin(latitudeDifference / 2), 2)
                + Math.cos(latitude1) * Math.cos(latitude2)
                * Math.pow(Math.sin(longitudeDifference / 2), 2);

        // Keep a between 0 and 1 to avoid decimal rouding problems
        a = Math.max(0, Math.min(1, a));

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_MILES * c;
    }

    // Return nearby stop names, ordered from nearest to furthest.
    public static ArrayList<String> findNearbyStops(double buildingLat, double buildingLong) throws Exception {
        //File to locate the CABS_Stops.csv and use Scanner to read the file
        File stopsFile = new File("data/CABS_Stops.csv");
        Scanner stopsReader = new Scanner(stopsFile);

        stopsReader.nextLine(); // Skip the header row
        // Matching positions belong together: stopNames.get(0) uses distances.get(0).
        ArrayList<String> stopNames = new ArrayList<>();
        ArrayList<Double> distances = new ArrayList<>();

        // Read every stop and calculate its distance from the building.
        while (stopsReader.hasNextLine()) {
            String line = stopsReader.nextLine();
            String[] columns = line.split(",", -1);
            String stopName = columns[0];

            // Some stops appear more than once in the CSV. Only add each name once.
            if (stopNames.contains(stopName)) {
                continue; // Skip this row and move to the next one
            }

            String latitude = columns[columns.length - 2].replace("\"", "");
            String longitude = columns[columns.length - 1].replace("\"", "");
            if (latitude.isBlank() || longitude.isBlank()) {
                continue;
            }

            double stopLat = Double.parseDouble(latitude);
            double stopLong = Double.parseDouble(longitude);
            double distance = distanceInMiles(buildingLat, buildingLong, stopLat, stopLong);

            // Only keep stops that are at most 0.3 miles away.
            if (distance <= 0.3) {
                stopNames.add(stopName);
                distances.add(distance);
            }
        }

        stopsReader.close();

        ArrayList<String> nearbyStops = new ArrayList<>();
        // Save the nearest remaining stop until the working list is empty.
        while (!stopNames.isEmpty()) {
            int nearestIndex = 0;

            // Find the position of the smallest distance still in the list.
            for (int i = 1; i < distances.size(); i++) {
                if (distances.get(i) < distances.get(nearestIndex)) {
                    nearestIndex = i;
                }
            }

            nearbyStops.add(stopNames.get(nearestIndex));

            // Remove both items so the next search finds the next nearest stop.
            stopNames.remove(nearestIndex);
            distances.remove(nearestIndex);
        }
        return nearbyStops; // An empty list means no stops are within 0.3 miles.
    }

    // Find routes serving each stop list, then return the routes they share.
    public static ArrayList<String> findSharedRoutes(ArrayList<String> originStops,
            ArrayList<String> destinationStops) throws Exception {
        ArrayList<String> originRoutes = new ArrayList<>();
        ArrayList<String> destinationRoutes = new ArrayList<>();
        ArrayList<String> sharedRoutes = new ArrayList<>();

        File routesFile = new File("data/CABS_Routes.csv");
        Scanner routesReader = new Scanner(routesFile);
        routesReader.nextLine(); // Skip the header row

        while (routesReader.hasNextLine()) {
            String line = routesReader.nextLine();
            String[] columns = line.split(",", -1);
            String route = columns[0];
            String stopName = columns[2];
            // Column 1 is stop_order; we will use it for travel direction later.

            // Add a route only once, even if it serves several nearby stops.
            if (originStops.contains(stopName) && !originRoutes.contains(route)) {
                originRoutes.add(route);
            }
            if (destinationStops.contains(stopName) && !destinationRoutes.contains(route)) {
                destinationRoutes.add(route);
            }
        }
        routesReader.close();

        System.out.println("Origin routes: " + originRoutes);
        System.out.println("Destination routes: " + destinationRoutes);

        // Check which origin routes also appear in the destination routes.
        for (int i = 0; i < originRoutes.size(); i++) {
            String route = originRoutes.get(i);
            if (destinationRoutes.contains(route)) {
                sharedRoutes.add(route);
            }
        }

        if (sharedRoutes.isEmpty()) {
            System.out.println("No shared routes found.");
        } else {
            System.out.println("Shared routes: " + sharedRoutes);
        }
        return sharedRoutes;
    }

    public static void main(String[] args) throws Exception {
        Scanner input = new Scanner(System.in);
        System.out.print("Enter the exact origin building name: ");
        String originName = input.nextLine();
        System.out.print("Enter the exact destination building name: ");
        String destinationName = input.nextLine();
        input.close();

        File buildingsFile = new File("data/Buildings.csv");
        Scanner buildingsReader = new Scanner(buildingsFile);
        buildingsReader.nextLine(); // Skip the header row

        // Each building needs its own coordinates and found flag.
        boolean originFound = false;
        boolean destinationFound = false;
        double originLat = 0;
        double originLong = 0;
        double destinationLat = 0;
        double destinationLong = 0;

        // Look for both buildings while reading the file.
        while (buildingsReader.hasNextLine()) {
            String line = buildingsReader.nextLine();
            String[] columns = line.split(",", -1);
            String buildingName = columns[0];

            if (buildingName.equals(originName) || buildingName.equals(destinationName)) {
                String latitude = columns[columns.length - 2].replace("\"", "");
                String longitude = columns[columns.length - 1].replace("\"", "");
                if (latitude.isBlank() || longitude.isBlank()) {
                    continue; // Skip buildings without coordinates
                }

                if (buildingName.equals(originName)) {
                    originLat = Double.parseDouble(latitude);
                    originLong = Double.parseDouble(longitude);
                    originFound = true;
                }

                // A separate if lets the same building be both origin and destination.
                if (buildingName.equals(destinationName)) {
                    destinationLat = Double.parseDouble(latitude);
                    destinationLong = Double.parseDouble(longitude);
                    destinationFound = true;
                }
            }

            if (originFound && destinationFound) {
                break; // Both buildings have been found
            }
        }
        buildingsReader.close();

        if (!originFound) {
            System.out.println("Origin building not found or coordinates are missing.");
        }
        if (!destinationFound) {
            System.out.println("Destination building not found or coordinates are missing.");
        }
        if (!originFound || !destinationFound) {
            return; // Only search for stops when both buildings have coordinates
        }

        // Keep both lists so we can use them for route matching next.
        ArrayList<String> originStops = findNearbyStops(originLat, originLong);
        ArrayList<String> destinationStops = findNearbyStops(destinationLat, destinationLong);

        if (originStops.isEmpty()) {
            System.out.println("No bus stops found within 0.3 miles of the origin.");
        }
        if (destinationStops.isEmpty()) {
            System.out.println("No bus stops found within 0.3 miles of the destination.");
        }

        // Save the shared routes for the next step: checking stop order.
        ArrayList<String> sharedRoutes = findSharedRoutes(originStops, destinationStops);
    }

}
