package foodsystem.src.main;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
class ExitException extends RuntimeException {}

public class Main {
    private static MenuLinkedList menu = new MenuLinkedList();
    private static int orderIdCounter = 1;
    private static Scanner scanner = new Scanner(System.in);
    private static String adminPassword = "admin123";
    private static String categoryFilter = null;

    // To navigate the system, a menu will be displayed and the user will be given options
    public static void main(String[] args) {
        loadSeedData("seed_data.txt");
        boolean status = false;
        while(!status){
            try {
                main_menu();
                int choice = readInt(null);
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
                int choice = readInt(null);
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
        CartLinkedList cart = new CartLinkedList();
        boolean running = true;
        while (running){
            try {
                customer_menu(cart);
                String option = readString("What would you like to order? (Type the name of the food, 'menu' to filter by category, or type 'checkout' to finish): ");
                if (option.equalsIgnoreCase("menu")) {
                    chooseFilter();
                } else if (option.equalsIgnoreCase("checkout")) {
                    if (cart.isEmpty()){
                        System.out.println("Your Cart is Empty.");
                    }else {
                        System.out.println("CheckOut: ");
                        int i = 1;
                        for (CartItem item = cart.getHead(); item != null; item = item.next) {
                            System.out.printf("%s. %s - %.2f - %d: %.2f\n", i, item.name, item.price, item.quantity, item.subtotal());
                            i++;
                        }
                        boolean confirmed = readYesNo(String.format("Your Current Total is RM%.2f. Confirm Order (Y/N): ", cart.cartTotal()));
                        if (confirmed) {
                            running = false;
                            System.out.printf("Your order has been received, kindly proceed to the counter and present your order ID:[ %d ] for payment, have a good day.\n\n", orderIdCounter);
                            orderIdCounter++;
                        }
                    }

                }else if (menu.findFood(option) == null) {
                    System.out.println("The food you have typed is not in the menu.");
                }else {
                    int quantity = readPositiveNumber("How many servings of " + option + " would you like: ");
                    FoodNode food = menu.findFood(option);
                    if (quantity <= 0){
                        System.out.println("Quantity must be at least 1.\n");
                    } else if (food == null) {
                        System.out.println("Food Item not Found!\n\n");
                    } else if (menu.adjustServings(option, quantity)){
                        cart.addToCart(food, quantity);
                    }
                }
            } catch (ExitException e){
                if (cart.isEmpty()){
                    return;
                }
                if (confirmCancelOrder(cart)){
                    return;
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

    static void customer_menu(CartLinkedList cart){
        System.out.print("\n\nCUSTOMER ACCESS\n");
        System.out.println("==============================================");
        if (categoryFilter == null) {
            menu.displayMenu();
        } else {
            System.out.println("Today's Menu (" + categoryFilter + "):");
            menu.displayMenuByCategory(categoryFilter);
        }
        System.out.println("==============================================");
        System.out.println("Cart Total: " + cart.cartTotal());
    }


    //Input helpers useful for validating input and making sure that the system dont crash
    private static int readInt(String prompt){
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

    private static double readDouble(String prompt){
        while(true){
            if (prompt != null) System.out.println(prompt);
            String line = scanner.nextLine().trim();
            if (line.equalsIgnoreCase("exit")){
                throw new ExitException();
            }
            try{
                return Double.parseDouble(line);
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

    private static int readPositiveNumber (String prompt){
        while(true){
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("Please enter a number greater than 0.");
        }
    }

    private static double readPositiveDouble(){
        while(true){
            double value = readDouble("Enter Price (Type exit to exit): ");
            if (Double.isFinite(value) && value > 0) return value;
            System.out.println("Please enter a number greater than 0.");
        }
    }

    //Admin Functions
    static void addNewFood(){
        try {
            String name = readString("Enter Food Name (Type exit to exit): ");
            String description = readString("Enter Food Description (Type exit to exit): ");
            String category = readString("Enter Food Category (Type exit to exit): ");
            double price = readPositiveDouble();
            if (price <= 0){
                System.out.println("Price must be greater than 0.");
                return;
            }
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
            int quantity = readPositiveNumber("Enter the Quantity (Type exit to exit): ");
            if(quantity <= 0){
                System.out.println("Quantity must be at least 1");
                return;
            }
            menu.restockFood(name, quantity);
        } catch (ExitException e){
            System.out.println("Cancelled.");
        }
    }

    //Customer menu filters, default is set to null
    private static void chooseFilter() {
        String input = readString("Enter a category (e.g. Starch), or press Enter / type 'all' to show the whole menu: ").trim();
        if (input.isEmpty() || input.equalsIgnoreCase("all")) {
            categoryFilter = null;
        } else if (menu.categoryExist(input)){
            categoryFilter = input;
        } else {
            System.out.printf("Category [%s] not found. Showing all menu.\n", input);
            categoryFilter = null;
        }
    }

    //Additional functions for cart and returning item if the user decides to not follow through with the order
    public static void returnCartToMenu(CartLinkedList cart){
        for(CartItem item = cart.getHead(); item != null; item = item.next){
            FoodNode food = menu.findFood(item.name);
            if (food != null){
                food.servings += item.quantity;
            } else {
                menu.addFood(item.name, item.description, item.category, item.price, item.quantity);
            }
        }
    }

    private static boolean confirmCancelOrder(CartLinkedList cart){
        while(true){
            System.out.println("Are you sure you want to cancel your order (Y/N)?");
            String answer = scanner.nextLine().trim();
            if (answer.equalsIgnoreCase("y")){
                returnCartToMenu(cart);
                System.out.println("Order Cancelled. Items have been returned to the menu.");
                return true;
            }
            if (answer.equalsIgnoreCase("n")){
                return false;
            }
            System.out.println("Please enter Y or N.");
        }
    }
}
