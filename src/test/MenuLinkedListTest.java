package foodsystem.src.test;

import foodsystem.src.main.FoodNode;
import foodsystem.src.main.MenuLinkedList;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Locale;
import static org.junit.Assert.*;

public class MenuLinkedListTest {

    private MenuLinkedList menu;
    private final PrintStream originalOut = System.out;
    private final Locale originalLocale = Locale.getDefault();
    private ByteArrayOutputStream outContent;

    // Initial setup before each test runs
    @Before
    public void setUp() {
        Locale.setDefault(Locale.US);
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        menu = new MenuLinkedList();
    }

    // Reset the console after each run
    @After
    public void tearDown() {
        System.setOut(originalOut);
        Locale.setDefault(originalLocale);
    }

    private String output() {
        return outContent.toString();
    }

    private void clearOutput() {
        outContent.reset();
    }

    private int countOccurrences(String text, String sub) {
        int count = 0, idx = 0;
        while ((idx = text.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    private void addSampleMenu() {
        menu.addFood("Paella", "Saffron rice with seafood", "Main", 8.50, 10);
        menu.addFood("Horchata", "Sweet tiger nut drink", "Drinks", 3.00, 20);
        menu.addFood("Churros", "Fried dough with chocolate", "Main", 2.50, 15);
    }

    // ---------- findFood ----------

    @Test
    public void findFood_findsExistingItemIgnoringCase() {
        addSampleMenu();
        FoodNode node = menu.findFood("horchata");
        assertNotNull(node);
        assertEquals("Horchata", node.name);
        assertEquals(3.00, node.price, 0.001);
    }

    @Test
    public void findFood_returnsNullForMissingItemOrEmptyList() {
        assertNull(menu.findFood("Pizza"));
        addSampleMenu();
        assertNull(menu.findFood("Pizza"));
    }

    // ---------- addFood ----------

    @Test
    public void addFood_storesAllFields() {
        menu.addFood("Paella", "Saffron rice with seafood", "Main", 8.50, 10);
        FoodNode node = menu.findFood("Paella");
        assertNotNull(node);
        assertEquals("Saffron rice with seafood", node.description);
        assertEquals("Main", node.category);
        assertEquals(8.50, node.price, 0.001);
        assertEquals(10, node.servings);
    }

    @Test
    public void addFood_duplicateNameIsRejectedIgnoringCase() {
        menu.addFood("Paella", "Saffron rice with seafood", "Main", 8.50, 10);
        clearOutput();
        menu.addFood("paella", "Another", "Main", 9.00, 5);
        String warning = output().toLowerCase();
        clearOutput();
        menu.displayMenu();
        assertEquals("Duplicate should not be added",
                1, countOccurrences(output().toLowerCase(), "paella"));
        assertTrue("Should advise the user to use Restock", warning.contains("restock"));
    }

    // ---------- displayMenu / displayMenuByCategory ----------

    @Test
    public void displayMenu_emptyMenuPrintsEmptyMessage() {
        menu.displayMenu();
        assertTrue(output().contains("Menu is Currently Empty."));
        assertFalse(output().contains("Today's Menu:"));
    }

    @Test
    public void displayMenu_printsFormattedItemsInInsertionOrder() {
        addSampleMenu();
        clearOutput();
        menu.displayMenu();
        String out = output();
        assertTrue(out.contains("Today's Menu:"));
        assertTrue(out.contains("[Main]Paella - Saffron rice with seafood | RM8.50 | 10 left"));
        int a = out.indexOf("Paella");
        int b = out.indexOf("Horchata");
        int c = out.indexOf("Churros");
        assertTrue("Items should appear in insertion order", a >= 0 && a < b && b < c);
    }

    @Test
    public void displayByCategory_showsOnlyMatchingCategoryIgnoringCase() {
        addSampleMenu();
        clearOutput();
        menu.displayMenuByCategory("main");
        String out = output();
        assertTrue(out.contains("Paella"));
        assertTrue(out.contains("Churros"));
        assertFalse(out.contains("Horchata"));
    }

    // ---------- deleteFood ----------

    @Test
    public void deleteFood_removesHeadMiddleAndTail() {
        addSampleMenu();
        menu.deleteFood("Paella");  // head
        menu.deleteFood("Horchata");   // middle (now head)
        assertNull(menu.findFood("Paella"));
        assertNull(menu.findFood("Horchata"));
        assertNotNull(menu.findFood("Churros"));
        menu.deleteFood("Churros");  // last remaining node
        clearOutput();
        menu.displayMenu();
        assertTrue(output().contains("Menu is Currently Empty."));
    }

    @Test
    public void deleteFood_missingItemPrintsMessageAndKeepsMenu() {
        addSampleMenu();
        menu.deleteFood("Pizza");
        assertTrue(output().contains("[Pizza] not found in the Menu."));
        assertNotNull(menu.findFood("Paella"));
    }

    // ---------- restockFood ----------

    @Test
    public void restockFood_increasesServings() {
        menu.addFood("Paella", "Saffron rice with seafood", "Main", 8.50, 10);
        menu.restockFood("Paella", 5);
        assertEquals(15, menu.findFood("Paella").servings);
        assertTrue(output().contains("Servings updated."));
    }

    @Test
    public void restockFood_negativeQuantityIsRejected() {
        menu.addFood("Paella", "Saffron rice with seafood", "Main", 8.50, 10);
        menu.restockFood("Paella", -5);
        assertEquals("Negative restock must not reduce servings",
                10, menu.findFood("Paella").servings);
    }

    // ---------- adjustServings ----------

    @Test
    public void adjustServings_validOrderReducesServings() {
        menu.addFood("Paella", "Saffron rice with seafood", "Main", 8.50, 10);
        assertTrue(menu.adjustServings("Paella", 3));
        assertEquals(7, menu.findFood("Paella").servings);
    }

    @Test
    public void adjustServings_rejectsTooManyZeroAndNegativeQuantities() {
        menu.addFood("Paella", "Saffron rice with seafood", "Main", 8.50, 10);
        assertFalse(menu.adjustServings("Paella", 11));
        assertTrue(output().contains("Not enough servings left. Only 10 servings available."));
        assertFalse(menu.adjustServings("Paella", 0));
        assertFalse(menu.adjustServings("Paella", -5));
        assertEquals("Servings must be unchanged after rejected orders",
                10, menu.findFood("Paella").servings);
    }

    @Test
    public void adjustServings_orderingExactStockRemovesItem() {
        addSampleMenu();
        assertTrue(menu.adjustServings("Horchata", 20));
        assertNull("Sold-out item should be removed", menu.findFood("Horchata"));
        assertNotNull(menu.findFood("Paella"));
        assertNotNull(menu.findFood("Churros"));
    }

    // ---------- categoryExist ----------

    @Test
    public void categoryExist_matchesIgnoringCaseAndSpacesAndHandlesUnknownOrNull() {
        assertFalse(menu.categoryExist("Main")); // empty list
        addSampleMenu();
        assertTrue(menu.categoryExist("drinks"));
        assertTrue(menu.categoryExist("  MAIN  "));
        assertFalse(menu.categoryExist("Dessert"));
        assertFalse(menu.categoryExist(null));
    }
}