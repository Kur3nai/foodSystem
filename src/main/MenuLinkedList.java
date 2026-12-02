package foodsystem.src.main;

public class MenuLinkedList {
    private FoodNode head;

    public MenuLinkedList() {
        this.head = null;
    }

    public void addFood(String name, String description, String category, double price, int servings) {
        if (findFood(name) != null){
            System.out.printf("[%s] already exists in the Menu. Please use Restock instead.\n", name);
            return;
        }
        if(head == null){
            head = new FoodNode(name, description, category, price, servings);
            return;
        }
        FoodNode current = head;
        while(current.next != null){
            current = current.next;
        }
        current.next = new FoodNode(name, description, category, price, servings);
    }

    public void displayMenu() {
        if (head == null){
            System.out.println("Menu is Currently Empty.");
            return;
        }
        FoodNode current = head;
        System.out.println("Today's Menu:");
        while(current != null){
            System.out.printf("-[%s]%s - %s | RM%.2f | %d left\n", current.category, current.name, current.description, current.price, current.servings);
            current = current.next;
        }
    }

    public void displayMenuByCategory(String category) {
        FoodNode current = head;
        boolean found = false;
        while(current != null){
            if(current.category.equalsIgnoreCase(category)){
                System.out.printf("-[%s]%s - %s | RM%.2f | %d left\n", current.category, current.name, current.description, current.price, current.servings);
                found = true;
            }
            current = current.next;
        }
        if(!found){
            System.out.printf("\nNo items found in category [%s]", category);
        }
    }

    public FoodNode findFood(String name) {
        FoodNode current = head;
        while(current != null){
            if(current.name.equalsIgnoreCase(name)){
                return current;
            }
            current = current.next;
        }
        return null;
    }

    public void deleteFood(String name) {
        FoodNode target = findFood(name);
        if(target == null){
            System.out.printf("\n[%s] not found in the Menu.", name);
            return;
        }
        if (target == head){
            head = head.next;
        } else {
            FoodNode current = head;
            while (current.next != target) {
                current = current.next;
            }
            current.next = target.next;
        }
    }

    public void restockFood(String name, int restockAmount) {
        if (restockAmount <= 0){
            System.out.println("Restock amount must be greater than 0.");
            return;
        }
        FoodNode target = findFood(name);
        if(target == null){
            System.out.printf("\n[%s] not found in the Menu.", name);
            return;
        }
        target.servings += restockAmount;
        System.out.println("Servings updated.");
    }

    /**
     * This function helps with checking if the
     * servings are enough based on the parameters given.
     * This function also prevents the user to input a
     * negative number in which it will break the system.
     * A message will be printed out based on what condition is met.
     * @param name
     * @param change
     * @return boolean
     */
    public boolean adjustServings(String name, int change) {
        if(change <= 0){
            System.out.println("\nOrder Quantity must be greater than 0");
            return false;
        }
        FoodNode target = findFood(name);
        if(target == null){
            System.out.printf("\n[%s] not found in the Menu.", name);
            return false;
        }
        int updated = target.servings - change;
        if (updated < 0){
            System.out.printf("\nNot enough servings left. Only %d servings available.\n", target.servings);
            return false;
        } else if (updated == 0){
            deleteFood(name);
        }
        target.servings = updated;
        return true;
    }

    /**
     * This Checks if the category the user is searching for
     * exist in the Linked list, if it does not detect
     * that the category is in the list, it will return false,
     * otherwise it will return true
     * @return boolean
     */

    public boolean categoryExist(String category){
        if (category == null) return false;
        FoodNode current = head;
        while (current != null){
            if (current.category.equalsIgnoreCase(category.trim())){
                return true;
            }
            current = current.next;
        }
        return false;
    }
}