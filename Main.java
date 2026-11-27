package foodsystem;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class Main {
    private static MenuLinkedList menu = new MenuLinkedList();
    private static int orderIdCounter = 1;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadSeedData("seed_data.txt");

        //Write your code here
        scanner.close();
    }

    private static void adminMode() {
        //Write your code here
    }

    private static void customerMode() {
        //Write your code here
    }

    // Helper method to populate initial data
    private static void loadSeedData(String filename) {
        try {
            File file = new File(filename);
            Scanner fileScanner = new Scanner(file);
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    menu.addFood(parts[0].trim(), parts[1].trim(), parts[2].trim(), 
                                 Double.parseDouble(parts[3].trim()), Integer.parseInt(parts[4].trim()));
                }
            }
            fileScanner.close();
            System.out.println("Seed data loaded successfully.");
        } catch (FileNotFoundException e) {
            System.out.println("No seed data found. Starting with empty menu.");
        }
    }
}
