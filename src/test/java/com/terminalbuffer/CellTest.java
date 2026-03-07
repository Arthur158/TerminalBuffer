package com.terminalbuffer;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class CellTest {

    @Test
    void defaultCellIsEmpty() {
        Cell cell = new Cell();
        assertNull(cell.ch);
        assertEquals(0, cell.foregroundColor);
        assertEquals(0, cell.backgroundColor);
        assertTrue(cell.styleFlags.isEmpty());
    }

    @Test
    void cellStoresConstructorValues() {
        var flags = new HashSet<String>();
        flags.add("bold");
        Cell cell = new Cell('A', 3, 7, flags);
        assertEquals('A', cell.ch);
        assertEquals(3, cell.foregroundColor);
        assertEquals(7, cell.backgroundColor);
        assertTrue(cell.styleFlags.contains("bold"));
    }

    @Test
    void constructorCopiesFlags() {
        var flags = new HashSet<String>();
        flags.add("bold");
        Cell cell = new Cell('A', 0, 0, flags);
        flags.add("italic"); // mutate original
        assertFalse(cell.styleFlags.contains("italic")); // cell unaffected
    }

    @Test
    void setForegroundColor() {
        Cell cell = new Cell();
        cell.setForegroundColor(5);
        assertEquals(5, cell.foregroundColor);
    }

    @Test
    void setBackgroundColor() {
        Cell cell = new Cell();
        cell.setBackgroundColor(12);
        assertEquals(12, cell.backgroundColor);
    }

    @Test
    void addStyleFlag() {
        Cell cell = new Cell();
        cell.addStyleFlag("underline");
        assertTrue(cell.styleFlags.contains("underline"));
    }

    @Test
    void removeStyleFlag() {
        Cell cell = new Cell();
        cell.addStyleFlag("bold");
        cell.removeStyleFlag("bold");
        assertFalse(cell.styleFlags.contains("bold"));
    }

    @Test
    void removeNonExistentFlagDoesNotThrow() {
        Cell cell = new Cell();
        assertDoesNotThrow(() -> cell.removeStyleFlag("italic"));
    }
}
