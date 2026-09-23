import java.io.File;
import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        //File to locate the Buildings.csv and use Scanner to read the file
        File buildingsFile = new File("../data/Buildings.csv");
        Scanner buildingsReader = new Scanner(buildingsFile);

        //read the file line by line and print first 5 lines to the console
        for (int i = 0; i < 5 && buildingsReader.hasNextLine(); i++) {
            String line = buildingsReader.nextLine();
            System.out.println(line);
        }

        buildingsReader.close();

        //File to locate the CABS_Stops.csv and use Scanner to read the file
        File stopsFile = new File("../data/CABS_Stops.csv");
        Scanner stopsReader = new Scanner(stopsFile);

        //read the file line by line and print first 5 lines to the console
        for (int i = 0; i < 5 && stopsReader.hasNextLine(); i++) {
            String line = stopsReader.nextLine();
            System.out.println(line);
        }

        stopsReader.close();

        //prompt the user to enter a building name and search for it in the Buildings.csv file
        Scanner inputScanner = new Scanner(System.in);
    }
}
