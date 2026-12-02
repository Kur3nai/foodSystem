package foodsystem.src.main;

class CartItem {
    String name;
    String description;
    String category;
    double price;
    int quantity;
    CartItem next;

    CartItem(String name, String description, String category, double price, int quantity){
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
        this.next = null;
    }

    CartItem(String name, double price, int quantity) {
        this(name, "", "", price, quantity);
    }

    double subtotal(){
        return price * quantity;
    }
}
