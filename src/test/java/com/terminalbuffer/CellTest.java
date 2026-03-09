package com.terminalbuffer;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class CellTest {

    /** A default cell has no character, default colors, and no style flags */
    @Test
    void defaultCell_isEmptyWithNoStylesOrColors() {
        Cell cell = new Cell();
        assertNull(cell.ch);
        assertEquals(0, cell.foregroundColor);
        assertEquals(0, cell.backgroundColor);
        assertTrue(cell.styleFlags.isEmpty());
    }

    /** Constructor arguments are stored and retrievable on the cell */
    @Test
    void constructor_storesAllProvidedValues() {
        var flags = new HashSet<String>();
        flags.add("bold");
        Cell cell = new Cell('A', 3, 7, flags);
        assertEquals('A', cell.ch);
        assertEquals(3, cell.foregroundColor);
        assertEquals(7, cell.backgroundColor);
        assertTrue(cell.styleFlags.contains("bold"));
    }

    /** The cell must copy the flags set so external mutations do not affect it */
    @Test
    void constructor_defensivelyCopiesStyleFlags() {
        var flags = new HashSet<String>();
        flags.add("bold");
        Cell cell = new Cell('A', 0, 0, flags);
        flags.add("italic");
        assertFalse(cell.styleFlags.contains("italic"));
    }

    /** setForegroundColor replaces the stored foreground color */
    @Test
    void setForegroundColor_updatesStoredColor() {
        Cell cell = new Cell();
        cell.setForegroundColor(5);
        assertEquals(5, cell.foregroundColor);
    }

    /** setBackgroundColor replaces the stored background color */
    @Test
    void setBackgroundColor_updatesStoredColor() {
        Cell cell = new Cell();
        cell.setBackgroundColor(12);
        assertEquals(12, cell.backgroundColor);
    }

    /** addStyleFlag makes the flag queryable on the cell */
    @Test
    void addStyleFlag_makesflagPresent() {
        Cell cell = new Cell();
        cell.addStyleFlag("underline");
        assertTrue(cell.styleFlags.contains("underline"));
    }

    /** removeStyleFlag makes a previously added flag absent */
    @Test
    void removeStyleFlag_makesFlagAbsent() {
        Cell cell = new Cell();
        cell.addStyleFlag("bold");
        cell.removeStyleFlag("bold");
        assertFalse(cell.styleFlags.contains("bold"));
    }

    /** Removing a flag that was never added must not throw */
    @Test
    void removeStyleFlag_absentFlagDoesNotThrow() {
        Cell cell = new Cell();
        assertDoesNotThrow(() -> cell.removeStyleFlag("italic"));
    }
}
