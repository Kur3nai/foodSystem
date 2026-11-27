package foodsystem;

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
        FoodNode current = head;
        while(current != null){
            System.out.println(current.name + ":  RM" + current.price + " " + current.servings);
            current = current.next;
        }
    }

    public void displayMenuByCategory(String category) {
        FoodNode current = head;
        while(current != null){
            if(current.category.equals(category)){
                System.out.println(current.name + ":  RM" + current.price);
            }
            current = current.next;
        }
    }

    public FoodNode findFood(String name) {
        FoodNode current = head;
        while(current != null){
            if(current.name.contains(name)){
                System.out.println(current.name + ":  RM" + current.price);
            }
            current = current.next;
        }
        return null; 
    }

    public void deleteFood(String name) {
        if (head == null) return;

        if (head.name.equals(name)){
            head = head.next;
            return;
        }

        FoodNode current = head;
        while (current.next != null){
            if (current.next.name.equals(name)){
                current.next = current.next.next;
                return;
            }
            current = current.next;
        }
    }

    public void restockFood(String name, int restockAmount) {
        FoodNode current = head;
        while(current != null){
            if (current.name.equals(name)){
                current.servings += restockAmount;
                return;
            }
            current = current.next;
        }
    }
}