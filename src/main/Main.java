package foodsystem.src.main;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
class ExitException extends RuntimeException {}

public class Main {
    private static MenuLinkedList menu = new MenuLinkedList();
    private static int orderIdCounter = 1;
    private static Scanner scanner = new Scanner(System.in);
    private static String adminPassword = "admin123";

    public static void main(String[] args) {
        loadSeedData("seed_data.txt");
        boolean status = false;

        while(!status){
            try {
                main_menu();
                int choice = verifyInput(null);
                switch(choice){
                    case 1 -> customerMode();
                    case 2 -> adminMode();
                    case 0 -> status = true;
                    default -> System.out.println("Invalid Choice. Please pick a number from menu.");
                }
            } catch (RuntimeException e){
                System.out.println("Something went wrong: " + e.getMessage());
            }
        }
        scanner.close();
    }

    private static void adminMode() {
        String password = readString("Enter Admin Password: ");
        boolean status = false;
        if (password.equals(adminPassword)){
            while (!status) {
                admin_menu();
                int choice = verifyInput(null);
                switch (choice) {
                    case 1 -> addNewFood();
                    case 2 -> removeFood();
                    case 3 -> restockFood();
                    case 0 -> status = true;
                    default -> System.out.println("Invalid Choice. Please pick a number from menu.");
                }
            }
        } else {
            System.out.println("Incorrect Password.");
        }
    }

    private static void customerMode() {
//        open cart, ordering loop, checkout & confirmation layer
        ArrayList<CartItem> cart = new ArrayList<>();
        boolean running = true;
        while (running){
            customer_menu(cart);
            String option = readString("What would you like to order? (Type the name of the food, or type 'checkout' to finish): ");
            if (option.equalsIgnoreCase("checkout")){
                System.out.println("CheckOut: ");
                int i = 1;
                for(CartItem item : cart){
                    System.out.printf("%s. %s - %.2f - %d: %.2f\n", i, item.name, item.price, item.quantity, item.subtotal());
                    i++;
                }
                boolean confirmed = readYesNo(String.format("Your Current Total is RM%.2f. Confirm Order (Y/N): ", cartTotal(cart)));
                if (confirmed){
                    running = false;
                    System.out.printf("Your order has been received, kindly proceed to the counter and present your order ID:[ %d ] for payment, have a good day.\n\n", orderIdCounter);
                    orderIdCounter++;
                }

            } else {
                int quantity = verifyInput("How many servings of " + option + " would you like: ");
                if(menu.findFood(option) != null){
                    addToCart(cart, menu.findFood(option), quantity);
                    menu.adjustServings(option, quantity);
                } else {
                    System.out.println("Food Item not Found!\n\n");
                }
            }
        }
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

    //Menu Layouts
    static void main_menu(){
        System.out.println();
        System.out.println("Welcome to the Cafeteria!");
        System.out.println("==============================================");
        System.out.println("1. Customer");
        System.out.println("2. Admin");
        System.out.println("Enter Choice (Enter 0 to Exit): ");
    }

    static void admin_menu(){
        System.out.print("\n\nADMIN ACCESS\n");
        System.out.println("==============================================");
        menu.displayMenu();
        System.out.println("==============================================");
        System.out.println("1. Add a New Food Item");
        System.out.println("2. Remove Food Item");
        System.out.println("3. Restock Food");
        System.out.println("Enter Choice (Enter 0 to Exit): ");
    }

    static void customer_menu(ArrayList<CartItem> cart){
        System.out.print("\n\nCUSTOMER ACCESS\n");
        System.out.println("==============================================");
        menu.displayMenu();
        System.out.println("==============================================");
        System.out.println("Cart Total: " + cartTotal(cart));
    }


    //Input Helpers
    private static int verifyInput(String prompt){
        while(true){
            if (prompt != null) System.out.println(prompt);
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("exit")){
                throw new ExitException();
            }
            try{
                return Integer.parseInt(line);
            } catch (NumberFormatException e){
                System.out.println("Invalid Input. Please Enter a Number!");
            }
        }
    }

    private static String readString(String prompt){
        while(true){
            System.out.println(prompt);
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("exit")){
                throw new ExitException();
            }
            if (!line.isEmpty()) return line;
            System.out.println("Input cannot be empty.");
        }
    }

    private static boolean readYesNo (String prompt){
        while (true){
            String answer = readString(prompt);
            if (answer.equalsIgnoreCase("y")) return true;
            if (answer.equalsIgnoreCase("n")) return false;
            System.out.println("Please enter Y or N.");
        }
    }

    //Admin Functions
    static void addNewFood(){
        try {
            String name = readString("Enter Food Name (Type exit to exit): ");
            String description = readString("Enter Food Description (Type exit to exit): ");
            String category = readString("Enter Food Category (Type exit to exit): ");
            double price = verifyInput("Enter Price (Type exit to exit): ");
            menu.addFood(name, description, category, price, 20);
        } catch (ExitException e) {
            System.out.println("Cancelled.");
        }
    }
    static void removeFood(){
        try{
            String name = readString("Enter Food Name to Delete (Type exit to exit): ");
            menu.deleteFood(name);
            System.out.println("Successfully Delete Item");
        } catch (ExitException e){
            System.out.println("Cancelled.");
        }
    }
    static void restockFood(){
        try{
            String name = readString("Which Food Would You Like to Restock (Type exit to exit): ");
            int quantity = verifyInput("Enter the Quantity (Type exit to exit): ");
            menu.restockFood(name, quantity);
        } catch (ExitException e){
            System.out.println("Cancelled.");
        }
    }

    //Customer Function
    static double cartTotal(ArrayList<CartItem> cart){
        double total = 0;
        for(CartItem item : cart){
            total += item.price * item.quantity;
        }
        return total;
    }

    static void addToCart(ArrayList<CartItem> cart, FoodNode food, int quantity){
        for (CartItem item : cart){
            if (item.name.equalsIgnoreCase(food.name)){
                item.quantity += quantity;
                return;
            }
        }
        cart.add(new CartItem(food.name, food.price, quantity));
    }
}
