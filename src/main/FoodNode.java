package foodsystem.src.main;

public class FoodNode {
    public String name;
    public String description;
    public String category; // e.g., "Vegetable", "Meat", "Starch"
    public double price;
    public int servings;
    public FoodNode next;

    public FoodNode(String name, String description, String category, double price, int servings) {
	this.name = name;
    this.description = description;
    this.category = category;
    this.price = price;
    this.servings = servings;
    this.next = null;
    }
}
