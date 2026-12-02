package foodsystem.src.main;

class CartItem {
    String name;
    double price;
    int quantity;
    CartItem next;

    CartItem(String name, double price, int quantity){
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.next = null;
    }

    double subtotal(){
        return price * quantity;
    }
}
