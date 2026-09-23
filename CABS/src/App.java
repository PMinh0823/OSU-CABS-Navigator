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
        input.close();

        //File to locate the Buildings.csv and use Scanner to read the file
        File buildingsFile = new File("../data/Buildings.csv");
        Scanner buildingsReader = new Scanner(buildingsFile);

        buildingsReader.nextLine(); // Skip the header row
        boolean found = false;

        // For now, assume building names and addresses do not contain commas
        while (buildingsReader.hasNextLine()) {
            String line = buildingsReader.nextLine();
            String[] columns = line.split(",", -1); //-1 means include trailing empty strings

            // Compare the full building name (column 0)
            if (columns[0].equals(buildingName)) {
                System.out.println("Found it!");
                System.out.println("Latitude: " + columns[2]);
                System.out.println("Longitude: " + columns[3]);
                found = true;
                break; // Stop searching after a match
            }
        }

        if (!found) {
            System.out.println("Building not found.");
        }

        buildingsReader.close();

        //File to locate the CABS_Stops.csv and use Scanner to read the file
        File stopsFile = new File("../data/CABS_Stops.csv");
        Scanner stopsReader = new Scanner(stopsFile);

        // //read the file line by line and print first 5 lines to the console
        // System.out.println();
        // for (int i = 0; i < 5 && stopsReader.hasNextLine(); i++) {
        //     String line = stopsReader.nextLine();
        //     System.out.println(line);
        // }

        stopsReader.close();

    }
}
