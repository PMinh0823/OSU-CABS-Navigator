import java.io.File;
import java.util.Scanner;

public class App {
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
