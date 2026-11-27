package foodsystem.src.main;

public class MenuLinkedList {
    private FoodNode head;

    public MenuLinkedList() {
        this.head = null;
    }

    public void addFood(String name, String description, String category, double price, int servings) {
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
        while(current != null){
            if(current.category.equals(category)){
                System.out.println();
                System.out.printf("-[%s]%s - %s | RM%.2f | %d left\n", current.category, current.name, current.description, current.price, current.servings);
            }
            current = current.next;
        }
        System.out.println();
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
        FoodNode target = findFood(name);
        if(target == null){
            System.out.printf("\n[%s] not found in the Menu.", name);
            return;
        }
        target.servings += restockAmount;
        System.out.println("Servings updated.");
    }

    public boolean adjustServings(String name, int change) {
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
        return false;
    }
}