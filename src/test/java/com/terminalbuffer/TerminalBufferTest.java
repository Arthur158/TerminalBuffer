package com.terminalbuffer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TerminalBufferTest {
    private TerminalBuffer buf;

    @BeforeEach
    void setUp() {
        buf = new TerminalBuffer(80, 24, 1000);
    }

    // ── Construction ──────────────────────────────────────────────────────────

    /** A new buffer should have exactly height rows and width columns */
    @Test
    void newBuffer_hasCorrectDimensions() {
        assertEquals(24, buf.screen.length);
        assertEquals(80, buf.screen[0].length);
    }

    /** Every cell must be initialised — no nulls, character defaults to null (empty) */
    @Test
    void newBuffer_allCellsInitialisedAndEmpty() {
        for (var row : buf.screen) {
            for (var cell : row) {
                assertNotNull(cell);
                assertNull(cell.ch);
            }
        }
    }

    /** Cursor must start at the top-left corner (0, 0) */
    @Test
    void newBuffer_cursorStartsAtOrigin() {
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    // ── Cell attributes ───────────────────────────────────────────────────────

    /** Setting a foreground color on a cell should persist on that cell */
    @Test
    void setCellForegroundColor_persistsOnCell() {
        buf.setCellForegroundColor(0, 0, 9);
        assertEquals(9, buf.screen[0][0].foregroundColor);
    }

    /** Setting a background color on a cell should persist on that cell */
    @Test
    void setCellBackgroundColor_persistsOnCell() {
        buf.setCellBackgroundColor(2, 5, 3);
        assertEquals(3, buf.screen[2][5].backgroundColor);
    }

    /** Adding a style flag should make it queryable; removing it should make it absent */
    @Test
    void styleFlag_canBeAddedAndRemoved() {
        buf.addCellStyleFlag(1, 1, "bold");
        assertTrue(buf.screen[1][1].styleFlags.contains("bold"));
        buf.removeCellStyleFlag(1, 1, "bold");
        assertFalse(buf.screen[1][1].styleFlags.contains("bold"));
    }

    /** Multiple independent style flags can coexist on the same cell */
    @Test
    void styleFlags_multipleCanCoexist() {
        buf.addCellStyleFlag(0, 0, "bold");
        buf.addCellStyleFlag(0, 0, "italic");
        buf.addCellStyleFlag(0, 0, "underline");
        assertTrue(buf.screen[0][0].styleFlags.contains("bold"));
        assertTrue(buf.screen[0][0].styleFlags.contains("italic"));
        assertTrue(buf.screen[0][0].styleFlags.contains("underline"));
    }

    /** Removing a style flag that was never added should not throw */
    @Test
    void styleFlag_removingAbsentFlagDoesNotThrow() {
        assertDoesNotThrow(() -> buf.removeCellStyleFlag(0, 0, "bold"));
    }

    // ── Cursor movement ───────────────────────────────────────────────────────

    /** Moving down by 1 increments the row */
    @Test
    void cursor_movesDownByAmount() {
        buf.moveCursor("down", 1);
        assertArrayEquals(new int[]{1, 0}, buf.cursor);
    }

    /** Moving right by 1 increments the column */
    @Test
    void cursor_movesRightByAmount() {
        buf.moveCursor("right", 1);
        assertArrayEquals(new int[]{0, 1}, buf.cursor);
    }

    /** Moving up decrements the row */
    @Test
    void cursor_movesUpByAmount() {
        buf.moveCursor("down", 3);
        buf.moveCursor("up", 2);
        assertArrayEquals(new int[]{1, 0}, buf.cursor);
    }

    /** Moving left decrements the column */
    @Test
    void cursor_movesLeftByAmount() {
        buf.moveCursor("right", 5);
        buf.moveCursor("left", 3);
        assertArrayEquals(new int[]{0, 2}, buf.cursor);
    }

    /** Cursor should support moving by more than 1 step at a time */
    @Test
    void cursor_movesMultipleStepsAtOnce() {
        buf.moveCursor("down", 5);
        buf.moveCursor("right", 10);
        assertArrayEquals(new int[]{5, 10}, buf.cursor);
    }

    /** Cursor must not move above row 0 */
    @Test
    void cursor_clampedAtTopEdge() {
        buf.moveCursor("up", 5);
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    /** Cursor must not move left of column 0 */
    @Test
    void cursor_clampedAtLeftEdge() {
        buf.moveCursor("left", 5);
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    /** Cursor must not move below the last row */
    @Test
    void cursor_clampedAtBottomEdge() {
        buf.moveCursor("down", 100);
        assertEquals(23, buf.cursor[0]);
    }

    /** Cursor must not move past the last column */
    @Test
    void cursor_clampedAtRightEdge() {
        buf.moveCursor("right", 100);
        assertEquals(79, buf.cursor[1]);
    }

    // ── overwriteLineAtRow ────────────────────────────────────────────────────

    /** Characters in the string are written into successive cells */
    @Test
    void overwriteLineAtRow_writesEachCharToCell() {
        buf.overwriteLineAtRow(0, "Hello");
        assertEquals('H', buf.screen[0][0].ch);
        assertEquals('e', buf.screen[0][1].ch);
        assertEquals('l', buf.screen[0][2].ch);
    }

    /** Cells beyond the written string length are cleared to null */
    @Test
    void overwriteLineAtRow_clearsTrailingCells() {
        buf.overwriteLineAtRow(0, "Hi");
        assertNull(buf.screen[0][2].ch);
        assertNull(buf.screen[0][79].ch);
    }

    /** Out-of-bounds row indices should be silently ignored */
    @Test
    void overwriteLineAtRow_silentlyIgnoresOutOfBoundsRow() {
        assertDoesNotThrow(() -> buf.overwriteLineAtRow(-1, "test"));
        assertDoesNotThrow(() -> buf.overwriteLineAtRow(24, "test"));
    }

    /** Writing an empty string clears all cells on that row */
    @Test
    void overwriteLineAtRow_emptyStringClearsEntireLine() {
        buf.overwriteLineAtRow(0, "Hello");
        buf.overwriteLineAtRow(0, "");
        for (int c = 0; c < 80; c++) assertNull(buf.screen[0][c].ch);
    }

    /** overwriteLine (cursor variant) writes to the row the cursor is on */
    @Test
    void overwriteLine_writesToCursorRow() {
        buf.moveCursor("down", 3);
        buf.overwriteLine("Test");
        assertEquals('T', buf.screen[3][0].ch);
    }

    /** overwriteLineWithChar fills every cell on the cursor row with that character */
    @Test
    void overwriteLineWithChar_fillsEntireRowWithCharacter() {
        buf.moveCursor("down", 1);
        buf.overwriteLineWithChar('*');
        for (int c = 0; c < 80; c++) assertEquals('*', buf.screen[1][c].ch);
    }

    // ── getLineAsString / getPartAsString ─────────────────────────────────────

    /** getLineAsString should return the written characters at the start of the line */
    @Test
    void getLineAsString_returnsWrittenCharacters() {
        buf.overwriteLineAtRow(0, "Hello");
        assertTrue(buf.getLineAsString(0).startsWith("Hello"));
    }

    /** getPartAsString returns only the characters in the given column range */
    @Test
    void getPartAsString_returnsOnlyRequestedColumnRange() {
        buf.overwriteLineAtRow(0, "Hello World");
        assertEquals("Hello", buf.getPartAsString(0, 0, 5));
    }

    /** A freshly initialised line should be blank (all nulls render as empty) */
    @Test
    void getLineAsString_freshLineIsBlank() {
        assertTrue(buf.getLineAsString(0).isBlank());
    }

    // ── insertLine ────────────────────────────────────────────────────────────

    /** The inserted line's content should appear at the specified row */
    @Test
    void insertLine_newContentAppearsAtTargetRow() {
        buf.insertLine(5, "Inserted");
        assertTrue(buf.getLineAsString(5).startsWith("Inserted"));
    }

    /** The previous screen[0] should be pushed into scrollback when a line is inserted */
    @Test
    void insertLine_displacesPreviousTopLineIntoScrollback() {
        buf.overwriteLineAtRow(0, "TopLine");
        buf.insertLine(0, "New");
        assertEquals(1, ((java.util.ArrayDeque<?>) buf.scrollableBuffer).size());
    }

    /** Scrollback must not grow beyond scrollableMaxSize */
    @Test
    void insertLine_scrollbackNeverExceedsMaxSize() {
        TerminalBuffer small = new TerminalBuffer(10, 3, 2);
        small.insertLine(0, "A");
        small.insertLine(0, "B");
        small.insertLine(0, "C");
        assertTrue(((java.util.ArrayDeque<?>) small.scrollableBuffer).size() <= 2);
    }

    // ── insertTextAtPosition ──────────────────────────────────────────────────

    /** Text inserted mid-line should appear between the left and right portions */
    @Test
    void insertTextAtPosition_splitsLineAroundInsertionPoint() {
        buf.overwriteLineAtRow(0, "HelloWorld");
        buf.insertTextAtPosition(0, 5, "---");
        assertTrue(buf.getLineAsString(0).startsWith("Hello---World"));
    }

    /** Inserting at column 0 prepends the text to the existing content */
    @Test
    void insertTextAtPosition_atColumnZeroPrependsText() {
        buf.overwriteLineAtRow(0, "World");
        buf.insertTextAtPosition(0, 0, "Hello ");
        assertTrue(buf.getLineAsString(0).startsWith("Hello World"));
    }

    /** insertText (cursor variant) uses the cursor's current column as the insertion point */
    @Test
    void insertText_insertsAtCursorColumn() {
        buf.overwriteLineAtRow(0, "HelloWorld");
        buf.moveCursor("left", 5);
        buf.insertText("---");
        assertTrue(buf.getLineAsString(0).startsWith("Hello---"));
    }

    // ── insertEmptyLineEndOfScreen ────────────────────────────────────────────

    /** After inserting an empty line at the bottom, the last row must be blank */
    @Test
    void insertEmptyLineAtBottom_lastRowBecomesBlank() {
        buf.overwriteLineAtRow(23, "ShouldScroll");
        buf.insertEmptyLineEndOfScreen();
        assertTrue(buf.getLineAsString(23).isBlank());
    }

    /** Text that exceeds line width should wrap onto the next row */
@Test
void insertText_wrapsOntoNextRowWhenLineIsFull() {
    buf = new TerminalBuffer(10, 5, 100);
    buf.insertTextAtPosition(0, 0, "ABCDEFGHIJKLMNO"); // 15 chars, width is 10
    assertEquals("ABCDEFGHIJ", buf.getLineAsString(0).substring(0, 10));
    assertEquals('K', buf.screen[1][0].ch);
}

/** Text inserted mid-line should push overflow onto the next row */
@Test
void insertText_midLineOverflow_wrapsToNextRow() {
    buf = new TerminalBuffer(10, 5, 100);
    buf.overwriteLineAtRow(0, "ABCDE12345"); // full line
    buf.insertTextAtPosition(0, 5, "XYZ"); // insert in middle, pushes "12345" right
    assertTrue(buf.getLineAsString(0).startsWith("ABCDEXYZ12"));
    assertEquals('3', buf.screen[1][0].ch);
}

/** Wrapped content should preserve the original character order across rows */
@Test
void insertText_wrappedContent_preservesCharacterOrder() {
    buf = new TerminalBuffer(5, 4, 100);
    buf.insertTextAtPosition(0, 0, "ABCDEFGHIJ"); // 10 chars across width-5 buffer
    assertEquals("ABCDE", buf.getLineAsString(0).substring(0, 5));
    assertEquals("FGHIJ", buf.getLineAsString(1).substring(0, 5));
}

/** Wrapping across multiple rows should work correctly */
@Test
void insertText_wrapsAcrossMultipleRows() {
    buf = new TerminalBuffer(5, 4, 100);
    buf.insertTextAtPosition(0, 0, "ABCDEFGHIJKLMNO"); // 15 chars, 3 full rows
    System.out.println("Row 0: '" + buf.getLineAsString(0) + "'");
    System.out.println("Row 1: '" + buf.getLineAsString(1) + "'");
    System.out.println("Row 2: '" + buf.getLineAsString(2) + "'");
    assertEquals("ABCDE", buf.getLineAsString(0).substring(0, 5));
    assertEquals("FGHIJ", buf.getLineAsString(1).substring(0, 5));
    assertEquals("KLMNO", buf.getLineAsString(2).substring(0, 5));
}

    // ── clearScreen ───────────────────────────────────────────────────────────

    /** Clearing the screen must blank every row */
    @Test
    void clearScreen_blanksEveryRow() {
        for (int i = 0; i < 24; i++) buf.overwriteLineAtRow(i, "data");
        buf.clearScreen();
        for (int i = 0; i < 24; i++) assertTrue(buf.getLineAsString(i).isBlank());
    }

    /** Clearing the screen must leave the scrollback buffer untouched */
    @Test
    void clearScreen_leavesScrollbackIntact() {
        buf.insertLine(0, "scrolled");
        int sbSizeBefore = ((java.util.ArrayDeque<?>) buf.scrollableBuffer).size();
        buf.clearScreen();
        assertEquals(sbSizeBefore, ((java.util.ArrayDeque<?>) buf.scrollableBuffer).size());
    }

    // ── clearScreenAndRollBack ────────────────────────────────────────────────

    /** clearScreenAndRollBack must empty the scrollback buffer */
    @Test
    void clearScreenAndRollBack_emptiesScrollback() {
        buf.insertLine(0, "scrolled");
        buf.clearScreenAndRollBack();
        assertEquals(0, ((java.util.ArrayDeque<?>) buf.scrollableBuffer).size());
    }

    /** clearScreenAndRollBack must also blank the screen */
    @Test
    void clearScreenAndRollBack_blanksScreen() {
        buf.overwriteLineAtRow(0, "data");
        buf.clearScreenAndRollBack();
        assertTrue(buf.getLineAsString(0).isBlank());
    }

    // ── getScreenAsString ─────────────────────────────────────────────────────

    /** Screen string for 24 rows must contain exactly 23 newlines */
    @Test
    void getScreenAsString_containsNewlinesBetweenRows() {
        long newlines = buf.getScreenAsString().chars().filter(c -> c == '\n').count();
        assertEquals(23, newlines);
    }

    /** Written content must appear in the screen string */
    @Test
    void getScreenAsString_includesWrittenContent() {
        buf.overwriteLineAtRow(5, "FindMe");
        assertTrue(buf.getScreenAsString().contains("FindMe"));
    }

    // ── getScreenAndScrollBackAsString ────────────────────────────────────────

    /** Lines that scrolled off the top must appear in the combined output */
    @Test
    void getScreenAndScrollBackAsString_includesScrolledOffLines() {
        buf.overwriteLineAtRow(0, "ScrolledOff");
        buf.insertEmptyLineEndOfScreen();
        assertTrue(buf.getScreenAndScrollBackAsString().contains("ScrolledOff"));
    }

    /** Scrollback content must appear before screen content in the combined output */
    @Test
    void getScreenAndScrollBackAsString_scrollbackAppearsBeforeScreen() {
        buf.overwriteLineAtRow(0, "OldLine");
        buf.insertEmptyLineEndOfScreen();
        buf.overwriteLineAtRow(0, "NewLine");
        String all = buf.getScreenAndScrollBackAsString();
        assertTrue(all.indexOf("OldLine") < all.indexOf("NewLine"));
    }

        // ── resize ────────────────────────────────────────────────────────────────

    /** After resize the screen array must match the new dimensions */
    @Test
    void resize_updatesScreenDimensions() {
        buf.resize(40, 12);
        assertEquals(12, buf.screen.length);
        assertEquals(40, buf.screen[0].length);
        assertEquals(40, buf.width);
        assertEquals(12, buf.height);
    }

    /** Content written before resize should still be visible after */
    @Test
    void resize_preservesExistingScreenContent() {
        buf.overwriteLineAtRow(0, "Hello");
        buf.resize(40, 12);
        assertTrue(buf.getScreenAsString().contains("Hello"));
    }

    @Test
    void resize_narrower_wrapsLongLines() {
        buf.overwriteLineAtRow(0, "ABCDEFGHIJ");
        buf.resize(5, 24);
        System.out.println("Row 0: '" + buf.getLineAsString(0) + "'");
        System.out.println("Row 1: '" + buf.getLineAsString(1) + "'");
        assertEquals("ABCDE", buf.getLineAsString(0));
        assertEquals('F', buf.screen[1][0].ch);
    }

    /** Scrollback content should be brought back onto the screen after resize */
    @Test
    void resize_preservesScrollbackContent() {
        buf.overwriteLineAtRow(0, "ScrolledOff");
        buf.insertEmptyLineEndOfScreen();
        buf.resize(40, 12);
        assertTrue(buf.getScreenAndScrollBackAsString().contains("ScrolledOff"));
    }

    /** Cursor should be reset to origin after resize */
    @Test
    void resize_resetsCursorToOrigin() {
        buf.moveCursor("down", 10);
        buf.moveCursor("right", 10);
        buf.resize(40, 12);
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    /** Resizing to the same dimensions should leave content unchanged */
@Test
void resize_toSameDimensions_preservesContent() {
    buf.overwriteLineAtRow(0, "Unchanged");
    System.out.println("Before resize:");
    System.out.println("'" + buf.getScreenAndScrollBackAsString() + "'");
    buf.resize(80, 24);
    System.out.println("After resize:");
    System.out.println("'" + buf.getLineAsString(0) + "'");
    assertTrue(buf.getLineAsString(0).startsWith("Unchanged"));
}
}
