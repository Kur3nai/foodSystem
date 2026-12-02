# Cafeteria Food Ordering System

A console-based Java application that simulates a cafeteria ordering system. Customers can browse the menu, filter by category, build a cart, and check out to receive an order ID. Admins can manage the menu by adding, removing, and restocking food items.

The menu and cart are both implemented with custom linked lists.

## Features

### Customer Mode
- Browse the full menu, or filter it by category
- Add items to a cart by typing the food name and a quantity
- Stock is reserved as items are added to the cart
- Running cart total is shown on every screen
- Checkout shows an itemized summary (name, price, quantity, subtotal) and asks for confirmation
- A unique order ID is issued on confirmation for payment at the counter
- Cancelling an order returns all cart items to the menu stock
- User cannot see the checkout page if the cart is empty

### Admin Mode (password protected)
- Add a new food item (name, description, category, price)
- Remove a food item
- Restock an existing food item

### General
- Seed data is loaded from a text file on startup
- Input validation on numbers, empty input and Y/N prompts
- Type `exit` at almost any prompt to go back or cancel

## Project Structure

```
foodsystem/src/main/
├── Main.java              # Entry point, menus and input handling (this file)
├── MenuLinkedList.java    # Linked list holding the food menu
├── CartLinkedList.java    # Linked list holding a customer's cart
├── FoodNode.java          # A single menu item
├── CartItem.java          # A single cart item
└── seed_data.txt          # Initial menu data (loaded at startup)
```

> `Main.java` depends on `MenuLinkedList`, `CartLinkedList`, `FoodNode` and `CartItem`, which must be present in the same package.

## Requirements

- Java 14 or later (the code uses arrow-style `switch` statements)

## Getting Started

1. Place all source files in the `foodsystem/src/main` package directory.
2. Put `seed_data.txt` in the directory you run the program from (the working directory).
3. Compile:
   ```bash
   javac foodsystem/src/main/*.java
   ```
4. Run:
   ```bash
   java foodsystem.src.main.Main
   ```

If `seed_data.txt` is not found, the program still starts, with an empty menu.

## Seed Data Format

Each line in `seed_data.txt` describes one food item, with five comma-separated fields:

```
name, description, category, price, servings
```

Example:

```
Spaghetti, Classic Italian pasta with homemade meatballs, Starch, 5.50, 20
Fried Rice, Wok-tossed rice with mixed vegetables and egg, Starch, 4.00, 20
```

Lines that do not have exactly five fields are skipped. Because fields are split on commas, descriptions should not contain commas.

## Usage

### Main Menu

```
Welcome to the Cafeteria!
1. Customer
2. Admin
Enter Choice (Enter 0 to Exit):
```

### Customer Flow

1. Choose `1` from the main menu.
2. At the prompt, you can:
   - Type the **name of a food** to order it, then enter the number of servings
   - Type `menu` to filter the menu by category (enter `all` to show everything)
   - Type `checkout` to review your cart and confirm the order
3. After confirming, you receive an order ID to present at the counter.
4. Typing `exit` with items in the cart asks whether you want to cancel the order. If you confirm, the items are returned to the menu stock.

### Admin Flow

1. Choose `2` from the main menu.
2. Enter the admin password (default: `admin123`).
3. Pick an option:
   - `1` Add a New Food Item (new items start with 20 servings)
   - `2` Remove Food Item
   - `3` Restock Food
   - `0` Return to the main menu

## Configuration

| Setting | Location | Default |
|---|---|---|
| Admin password | `adminPassword` in `Main.java` | `admin123` |
| Seed data file | `loadSeedData("seed_data.txt")` in `main` | `seed_data.txt` |
| Starting stock for admin-added items | `addNewFood()` | `20` |
| Currency | Checkout message | RM (Malaysian Ringgit) |

> **Security note:** the admin password is hard-coded for simplicity. Change it before using this anywhere beyond a classroom or demo.

## Known Limitations

- Orders are held in memory only; nothing is saved when the program exits (menu changes and order IDs reset on each run).
- The order ID counter starts at 1 on every launch.
- The admin password is stored in plain text in the source.

