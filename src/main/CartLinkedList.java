package foodsystem.src.main;

public class CartLinkedList {
    private CartItem head;

    public void addToCart(FoodNode food, int quantity){
        CartItem current = head;
        while(current != null){
            if(current.name.equalsIgnoreCase(food.name)){
                current.quantity += quantity;
                return;
            }
            current = current.next;
        }

        CartItem newItem = new CartItem(food.name, food.description, food.category, food.price, quantity);
        if(head == null){
            head = newItem;
            return;
        }
        current = head;
        while (current.next != null){
            current = current.next;
        }
        current.next = newItem;
    }

    public double cartTotal(){
        double total = 0;
        CartItem current = head;
        while (current != null){
            total += current.subtotal();
            current = current.next;
        }
        return total;
    }

    public boolean isEmpty(){
        return head == null;
    }

    public CartItem getHead(){
        return head;
    }
}
