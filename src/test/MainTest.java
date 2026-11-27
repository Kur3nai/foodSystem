package foodsystem.src.test;

import foodsystem.src.main.FoodNode;
import foodsystem.src.main.MenuLinkedList;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class MainTest {

    private MenuLinkedList menu;

    @Before
    public void setUp() {
        menu = new MenuLinkedList();   // fresh list before every test
        menu.addFood("Chicken Chop", "Grilled", "Western", 12.50, 10);
        menu.addFood("Fish and Chips", "Fried", "Western", 10.00, 5);
        menu.addFood("Nasi Lemak", "Coconut rice", "Local", 6.00, 8);
    }

    // helper used by the misspelling tests
    private void addSpaghetti() {
        menu.addFood("Spaghetti", "Bolognese", "Western", 11.00, 6);
    }

    // Function: Find Food

    @Test
    public void findFood_existingName_returnsNode() {
        FoodNode node = menu.findFood("Chicken Chop");
        assertNotNull(node);
        assertEquals("Chicken Chop", node.name);
        assertEquals(12.50, node.price, 0.001);
    }

    @Test
    public void findFood_ignoresCase() {
        assertNotNull(menu.findFood("chicken chop"));
    }

    @Test
    public void findFood_missingName_returnsNull() {
        assertNull(menu.findFood("Pizza"));
    }

    @Test
    public void findFood_emptyList_returnsNull() {
        assertNull(new MenuLinkedList().findFood("Anything"));
    }

    @Test
    public void findFood_emptyString_returnsNull() {
        assertNull(menu.findFood(""));
    }

    @Test
    public void findFood_nullName_returnsNull() {
        assertNull(menu.findFood(null));
    }

    @Test
    public void findFood_duplicateNames_returnsFirst() {
        menu.addFood("Chicken Chop", "Different one", "Western", 99.00, 1);
        assertEquals(12.50, menu.findFood("Chicken Chop").price, 0.001);
    }

    // Misspelled / unusual names

    @Test
    public void findFood_misspelledName_returnsNull() {
        addSpaghetti();
        assertNull(menu.findFood("sp4gh3tti"));
    }

    @Test
    public void findFood_correctSpellingAnyCase_returnsNode() {
        addSpaghetti();
        assertNotNull(menu.findFood("spaghetti"));
        assertNotNull(menu.findFood("SPAGHETTI"));
        assertNotNull(menu.findFood("SpAgHeTtI"));
    }

    @Test
    public void findFood_missingLetter_returnsNull() {
        addSpaghetti();
        assertNull(menu.findFood("Spaghet"));     // partial name
        assertNull(menu.findFood("Spagheti"));    // one 't' missing
    }

    @Test
    public void findFood_extraSpaces_returnsNull() {
        addSpaghetti();
        // findFood does not trim; Main's readString does that before calling it
        assertNull(menu.findFood(" Spaghetti "));
    }

    @Test
    public void deleteFood_misspelledName_removesNothing() {
        addSpaghetti();
        menu.deleteFood("sp4gh3tti");
        assertNotNull(menu.findFood("Spaghetti"));
        assertNotNull(menu.findFood("Chicken Chop"));
    }

    @Test
    public void adjustServings_misspelledName_leavesStockUnchanged() {
        addSpaghetti();
        menu.adjustServings("sp4gh3tti", 2);
        assertEquals(6, menu.findFood("Spaghetti").servings);
    }

    @Test
    public void restockFood_misspelledName_leavesStockUnchanged() {
        addSpaghetti();
        menu.restockFood("sp4gh3tti", 10);
        assertEquals(6, menu.findFood("Spaghetti").servings);
    }

    // Function: Add Food

    @Test
    public void addFood_newItemCanBeFound() {
        menu.addFood("Roti Canai", "Flatbread", "Local", 2.00, 20);
        FoodNode node = menu.findFood("Roti Canai");
        assertNotNull(node);
        assertEquals(20, node.servings);
    }

    @Test
    public void addFood_toEmptyList_becomesFirstItem() {
        MenuLinkedList empty = new MenuLinkedList();
        empty.addFood("Solo", "Only one", "Misc", 1.00, 1);
        assertNotNull(empty.findFood("Solo"));
    }

    @Test
    public void addFood_keepsExistingItems() {
        menu.addFood("Roti Canai", "Flatbread", "Local", 2.00, 20);
        assertNotNull(menu.findFood("Chicken Chop"));
        assertNotNull(menu.findFood("Roti Canai"));
    }

    // Function: Delete Food

    @Test
    public void deleteFood_head() {
        menu.deleteFood("Chicken Chop");
        assertNull(menu.findFood("Chicken Chop"));
        assertNotNull(menu.findFood("Fish and Chips"));
        assertNotNull(menu.findFood("Nasi Lemak"));
    }

    @Test
    public void deleteFood_middle() {
        menu.deleteFood("Fish and Chips");
        assertNull(menu.findFood("Fish and Chips"));
        assertNotNull(menu.findFood("Chicken Chop"));
        assertNotNull(menu.findFood("Nasi Lemak"));
    }

    @Test
    public void deleteFood_tail() {
        menu.deleteFood("Nasi Lemak");
        assertNull(menu.findFood("Nasi Lemak"));
        assertNotNull(menu.findFood("Fish and Chips"));
    }

    @Test
    public void deleteFood_missingName_leavesListUnchanged() {
        menu.deleteFood("Pizza");
        assertNotNull(menu.findFood("Chicken Chop"));
        assertNotNull(menu.findFood("Fish and Chips"));
        assertNotNull(menu.findFood("Nasi Lemak"));
    }

    @Test
    public void deleteFood_emptyList_doesNotThrow() {
        new MenuLinkedList().deleteFood("Anything");
    }

    @Test
    public void deleteFood_onlyItem_leavesEmptyList() {
        MenuLinkedList single = new MenuLinkedList();
        single.addFood("Solo", "Only one", "Misc", 1.00, 1);
        single.deleteFood("Solo");
        assertNull(single.findFood("Solo"));
    }

    @Test
    public void deleteFood_duplicateNames_removesOnlyFirst() {
        menu.addFood("Chicken Chop", "Different one", "Western", 99.00, 1);
        menu.deleteFood("Chicken Chop");
        FoodNode remaining = menu.findFood("Chicken Chop");
        assertNotNull(remaining);
        assertEquals(99.00, remaining.price, 0.001);
    }

    // Function: Restock

    @Test
    public void restockFood_increasesStock() {
        menu.restockFood("Nasi Lemak", 10);
        assertEquals(18, menu.findFood("Nasi Lemak").servings);
    }

    @Test
    public void restockFood_missingName_doesNotThrow() {
        menu.restockFood("Pizza", 10);
    }

    // Function: Adjust Servings

    @Test
    public void adjustServings_reducesStock() {
        menu.adjustServings("Chicken Chop", 3);
        assertEquals(7, menu.findFood("Chicken Chop").servings);
    }

    @Test
    public void adjustServings_oneServing_leavesRestOfStock() {
        menu.adjustServings("Nasi Lemak", 1);
        assertEquals(7, menu.findFood("Nasi Lemak").servings);
    }

    @Test
    public void adjustServings_moreThanStock_leavesStockUnchanged() {
        menu.adjustServings("Fish and Chips", 6);   // only 5 available
        assertEquals(5, menu.findFood("Fish and Chips").servings);
    }

    @Test
    public void adjustServings_exactStock_removesItemFromMenu() {
        menu.adjustServings("Fish and Chips", 5);
        assertNull(menu.findFood("Fish and Chips"));
    }

    @Test
    public void adjustServings_missingName_doesNotThrow() {
        menu.adjustServings("Pizza", 1);
    }

    @Test
    public void adjustServings_negativeChange_increasesStock() {
        menu.adjustServings("Chicken Chop", -5);
        assertEquals(15, menu.findFood("Chicken Chop").servings);   // 10 - (-5)
    }

    @Test
    public void adjustServings_zeroChange_leavesStockUnchanged() {
        menu.adjustServings("Chicken Chop", 0);
        assertEquals(10, menu.findFood("Chicken Chop").servings);
    }

    @Test
    public void restockFood_negativeAmount_reducesStock() {
        menu.restockFood("Nasi Lemak", -5);
        assertEquals(3, menu.findFood("Nasi Lemak").servings);
    }
}