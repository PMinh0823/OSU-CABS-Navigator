import java.io.File;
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

    public static void main(String[] args) throws Exception {
        // Ask for the building name before searching the file
        Scanner input = new Scanner(System.in);
        System.out.print("Enter the exact building name: ");
        String buildingName = input.nextLine();

        // Ask for the bus stop name to calculate the distance from the building
        System.out.print("Enter the exact bus stop name: ");
        String stopName = input.nextLine();
        input.close();

        //File to locate the Buildings.csv and use Scanner to read the file
        File buildingsFile = new File("data/Buildings.csv");
        Scanner buildingsReader = new Scanner(buildingsFile);

        buildingsReader.nextLine(); // Skip the header row
        boolean buildingFound = false;
        double buildingLat = 0;
        double buildingLong = 0;

        // Search for the building name in the Buildings.csv file and print the latitude and longitude if found
        while (buildingsReader.hasNextLine()) {
            String line = buildingsReader.nextLine();
            String[] columns = line.split(",", -1); //-1 means include trailing empty strings

            // Compare the full building name (column 0) and retrieve the latitude and longitude (columns 2 and 3)
            if (columns[0].equals(buildingName)) {
                // Coordinates are the last two columns; remove CSV quotation marks.
                String latitude = columns[columns.length - 2].replace("\"", "");
                String longitude = columns[columns.length - 1].replace("\"", "");
                if (latitude.isBlank() || longitude.isBlank()) { //check if either coordinate is missing
                    break;
                }
                System.out.print("Found Building!");
                System.out.println(" Latitude: " + latitude + " Longitude: " + longitude);
                buildingLat = Double.parseDouble(latitude);
                buildingLong = Double.parseDouble(longitude);
                buildingFound = true;
                break; // Stop searching after a match
            }
        }
        if (!buildingFound) {
            System.out.println("Building not found or coordinates are missing.");
        }

        buildingsReader.close();

        //File to locate the CABS_Stops.csv and use Scanner to read the file
        File stopsFile = new File("data/CABS_Stops.csv");
        Scanner stopsReader = new Scanner(stopsFile);

        stopsReader.nextLine(); // Skip the header row
        boolean stopFound = false;
        double stopLat = 0;
        double stopLong = 0;

        // Search for the bus stop name in the CABS_Stops.csv file and print the latitude and longitude if found
        while (stopsReader.hasNextLine()) {
            String line = stopsReader.nextLine();
            String[] columns = line.split(",", -1); //-1 means include trailing empty strings

            // Stop name is column 0; the final columns are latitude, then longitude.
            if (columns[0].equals(stopName)) {
                String latitude = columns[columns.length - 2].replace("\"", "");
                String longitude = columns[columns.length - 1].replace("\"", "");
                if (latitude.isBlank() || longitude.isBlank()) { //check if either coordinate is missing
                    break;
                }
                System.out.print("Found Bus Stop!");
                System.out.println(" Latitude: " + latitude + " Longitude: " + longitude);
                stopLat = Double.parseDouble(latitude);
                stopLong = Double.parseDouble(longitude);
                stopFound = true;
                break; // Stop searching after a match
            }
        }
        if (!stopFound) {
            System.out.println("Bus stop not found or coordinates are missing.");
        }

        stopsReader.close();

        // Only calculate and print the distance when both locations were found.
        if (buildingFound && stopFound) {
            double distance = distanceInMiles(buildingLat, buildingLong, stopLat, stopLong);
            System.out.println("Distance: " + distance + " miles");
        }

    }
}
