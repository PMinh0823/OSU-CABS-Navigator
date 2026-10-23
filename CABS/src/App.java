import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class App {
    private static final double WALKING_SPEED_MPH = 3.0;

    // Find the CSV files when running from either the project root or CABS.
    public static File dataFile(String name) {
        File folder = new File("data");
        if (!folder.isDirectory()) {
            folder = new File("../data");
        }
        return new File(folder, name);
    }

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

    // Estimate walking time using the same assumed pace for every walking segment.
    public static double walkingMinutes(double distanceMiles) {
        return distanceMiles / WALKING_SPEED_MPH * 60;
    }

    // Return nearby stop names, ordered from nearest to furthest.
    public static ArrayList<String> findNearbyStops(double buildingLat, double buildingLong) throws Exception {
        //File to locate the CABS_Stops.csv and use Scanner to read the file
        File stopsFile = dataFile("CABS_Stops.csv");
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

        File routesFile = dataFile("CABS_Routes.csv");
        Scanner routesReader = new Scanner(routesFile);
        routesReader.nextLine(); // Skip the header row

        while (routesReader.hasNextLine()) {
            String line = routesReader.nextLine();
            String[] columns = line.split(",", -1);
            String route = columns[0];
            String stopName = columns[2];
            // Column 1 is stop_order; readRouteStops uses it for travel direction.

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

    // Read one route's stops into the positions given by stop_order.
    public static ArrayList<String> readRouteStops(String routeName) throws Exception {
        ArrayList<String> routeStops = new ArrayList<>();
        Scanner reader = new Scanner(dataFile("CABS_Routes.csv"));
        reader.nextLine(); // Skip the header

        while (reader.hasNextLine()) {
            String[] columns = reader.nextLine().split(",", -1);
            if (columns[0].equals(routeName)) {
                int order = Integer.parseInt(columns[1]);
                // Make room for this stop, even if CSV rows are out of order.
                while (routeStops.size() < order) {
                    routeStops.add("");
                }
                if (order < 1 || !routeStops.get(order - 1).isEmpty()) {
                    reader.close();
                    throw new Exception("Invalid or duplicate stop_order for " + routeName);
                }
                routeStops.set(order - 1, columns[2]);
            }
        }
        reader.close();
        if (routeStops.contains("")) {
            throw new Exception("Missing stop_order for " + routeName);
        }
        return routeStops;
    }

    // Return a stop's latitude and longitude, in that order.
    public static double[] stopCoordinates(String stopName) throws Exception {
        Scanner reader = new Scanner(dataFile("CABS_Stops.csv"));
        reader.nextLine(); // Skip the header
        while (reader.hasNextLine()) {
            String[] columns = reader.nextLine().split(",", -1);
            if (columns[0].equals(stopName)) {
                double latitude = Double.parseDouble(columns[columns.length - 2].replace("\"", ""));
                double longitude = Double.parseDouble(columns[columns.length - 1].replace("\"", ""));
                reader.close();
                return new double[] {latitude, longitude};
            }
        }
        reader.close();
        throw new Exception("Coordinates not found for bus stop: " + stopName);
    }

    // Prefer a nearby stop where the bus starts toward the exit.
    // If every trip starts with a detour, allow those trips on the second attempt.
    public static void printTrip(String originName, String destinationName,
            ArrayList<String> originStops, ArrayList<String> destinationStops,
            ArrayList<String> sharedRoutes, double originLat, double originLong,
            double destinationLat, double destinationLong) throws Exception {
        for (int attempt = 0; attempt < 2; attempt++) {
            for (String boardingStop : originStops) {
                for (String exitStop : destinationStops) {
                    if (boardingStop.equals(exitStop)) {
                        continue; // A bus ride must start and end at different stops.
                    }

                    String bestRoute = "";
                    ArrayList<String> bestRouteStops = new ArrayList<>();
                    int bestBoardIndex = -1;
                    int bestExitIndex = -1;
                    int fewestStops = Integer.MAX_VALUE;
                    ArrayList<String> possibleRoutes = new ArrayList<>();

                    for (String route : sharedRoutes) {
                        ArrayList<String> routeStops = readRouteStops(route);
                        int boardIndex = routeStops.indexOf(boardingStop);
                        int exitIndex = routeStops.indexOf(exitStop);
                        if (boardIndex == -1 || exitIndex == -1) {
                            continue; // This route does not serve both stops.
                        }

                        int stopsToRide = exitIndex - boardIndex;
                        // These six CABS routes loop in the direction of stop_order.
                        // Source: ttm.osu.edu/sites/default/files/documents/cabs-system-map.pdf
                        boolean isLoop = route.equals("BE") || route.equals("CC") || route.equals("CLS")
                                || route.equals("ER") || route.equals("MC") || route.equals("NWC");
                        if (stopsToRide < 0) {
                            if (!isLoop) {
                                continue; // Never travel backward through a non-loop route.
                            }
                            // Reach the end of the list, then continue from the first stop.
                            stopsToRide += routeStops.size();
                        }

                        // Keep every route that can travel between these exact stops.
                        possibleRoutes.add(route + " (" + stopsToRide + " stops)");

                        if (attempt == 0) {
                            int nextIndex = (boardIndex + 1) % routeStops.size();
                            double[] boardCoordinates = stopCoordinates(boardingStop);
                            double[] nextCoordinates = stopCoordinates(routeStops.get(nextIndex));
                            double[] exitCoordinates = stopCoordinates(exitStop);
                            double boardDistance = distanceInMiles(boardCoordinates[0], boardCoordinates[1],
                                    exitCoordinates[0], exitCoordinates[1]);
                            double nextDistance = distanceInMiles(nextCoordinates[0], nextCoordinates[1],
                                    exitCoordinates[0], exitCoordinates[1]);
                            if (nextDistance >= boardDistance) {
                                continue; // Try a stop where the bus starts toward the exit instead.
                            }
                        }

                        if (stopsToRide < fewestStops) {
                            bestRoute = route;
                            bestRouteStops = routeStops;
                            bestBoardIndex = boardIndex;
                            bestExitIndex = exitIndex;
                            fewestStops = stopsToRide;
                        }
                    }

                    if (bestRoute.isEmpty()) {
                        continue; // Try another pair of nearby stops.
                    }

                    double[] boardCoordinates = stopCoordinates(boardingStop);
                    double[] exitCoordinates = stopCoordinates(exitStop);
                    double walkToStop = distanceInMiles(originLat, originLong,
                            boardCoordinates[0], boardCoordinates[1]);
                    double walkFromStop = distanceInMiles(exitCoordinates[0], exitCoordinates[1],
                            destinationLat, destinationLong);
                    double totalWalking = walkToStop + walkFromStop;
                    double directDistance = distanceInMiles(originLat, originLong,
                            destinationLat, destinationLong);

                    int nextIndex = (bestBoardIndex + 1) % bestRouteStops.size();
                    System.out.println("\nOrigin: " + originName);
                    System.out.println("Destination: " + destinationName);
                    System.out.println("1. Start at " + originName + ".");
                    System.out.printf("2. Walk to %s bus stop (%.3f miles, about %.1f minutes).%n",
                            boardingStop, walkToStop, walkingMinutes(walkToStop));
                    System.out.println("   Possible routes to " + exitStop + ": " + possibleRoutes);
                    System.out.println("3. Take " + bestRoute + " toward "
                            + bestRouteStops.get(nextIndex) + " (the next stop).");
                    System.out.println("   Ride " + fewestStops + " stop(s) after boarding.");

                    // Print the actual forward sequence so the direction is clear.
                    System.out.print("   Bus stops: " + boardingStop);
                    for (int step = 1; step <= fewestStops; step++) {
                        int index = (bestBoardIndex + step) % bestRouteStops.size();
                        System.out.print(" -> " + bestRouteStops.get(index));
                    }
                    System.out.println();
                    if (bestExitIndex < bestBoardIndex) {
                        System.out.println("   Continue around the loop past the last listed stop.");
                    }
                    System.out.println("4. Get off at " + exitStop + " bus stop.");
                    System.out.printf("5. Walk to %s (%.3f miles, about %.1f minutes).%n",
                            destinationName, walkFromStop, walkingMinutes(walkFromStop));

                    System.out.printf("%nTotal walking with CABS: %.3f miles (about %.1f minutes).%n",
                            totalWalking, walkingMinutes(totalWalking));
                    System.out.printf("Walking directly from origin to destination: %.3f miles "
                            + "(about %.1f minutes).%n", directDistance, walkingMinutes(directDistance));
                    double walkingSaved = directDistance - totalWalking;
                    if (Math.abs(walkingSaved) < 0.0005) {
                        System.out.println("Both options require about the same amount of walking.");
                    } else if (walkingSaved > 0) {
                        System.out.printf("Taking CABS saves %.3f miles of walking "
                                + "(about %.1f minutes of walking).%n",
                                walkingSaved, walkingMinutes(walkingSaved));
                    } else {
                        System.out.printf("Walking directly saves %.3f miles of walking "
                                + "compared with this CABS trip (about %.1f minutes of walking).%n",
                                -walkingSaved, walkingMinutes(-walkingSaved));
                    }
                    return; // One complete itinerary is enough for this milestone.
                }
            }
        }
        System.out.println("No valid single-route trip found between nearby stops.");
    }

    public static void main(String[] args) throws Exception {
        Scanner input = new Scanner(System.in);
        System.out.print("Enter the exact origin building name: ");
        String originName = input.nextLine().trim();
        System.out.print("Enter the exact destination building name: ");
        String destinationName = input.nextLine().trim();
        input.close();

        File buildingsFile = dataFile("Buildings.csv");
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

        if (originName.equals(destinationName)) {
            System.out.println("You are already at the destination. No bus is needed.");
            return;
        }

        // Keep both lists for choosing the boarding and exit stops.
        ArrayList<String> originStops = findNearbyStops(originLat, originLong);
        ArrayList<String> destinationStops = findNearbyStops(destinationLat, destinationLong);

        if (originStops.isEmpty()) {
            System.out.println("No bus stops found within 0.3 miles of the origin.");
        }
        if (destinationStops.isEmpty()) {
            System.out.println("No bus stops found within 0.3 miles of the destination.");
        }

        if (originStops.isEmpty() || destinationStops.isEmpty()) {
            return;
        }

        ArrayList<String> sharedRoutes = findSharedRoutes(originStops, destinationStops);
        if (sharedRoutes.isEmpty()) {
            return;
        }
        printTrip(originName, destinationName, originStops, destinationStops, sharedRoutes,
                originLat, originLong, destinationLat, destinationLong);
        System.out.printf("Walking times assume %.1f mph and straight-line distances; "
                + "actual walking paths may be longer.%n", WALKING_SPEED_MPH);
        System.out.println("This uses static routes; bus ride and waiting times are not included.");
    }

}
