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

    @Test
    void gridIsCorrectSize() {
        assertEquals(24, buf.screen.length);
        assertEquals(80, buf.screen[0].length);
    }

    @Test
    void allCellsInitialized() {
        for (var row : buf.screen) {
            for (var cell : row) {
                assertNotNull(cell);
                assertNull(cell.ch);
            }
        }
    }

    @Test
    void cursorStartsAtOrigin() {
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    // ── Cell attributes ───────────────────────────────────────────────────────

    @Test
    void setCellForegroundColor() {
        buf.setCellForegroundColor(0, 0, 9);
        assertEquals(9, buf.screen[0][0].foregroundColor);
    }

    @Test
    void setCellBackgroundColor() {
        buf.setCellBackgroundColor(2, 5, 3);
        assertEquals(3, buf.screen[2][5].backgroundColor);
    }

    @Test
    void addAndRemoveCellStyleFlag() {
        buf.addCellStyleFlag(1, 1, "bold");
        assertTrue(buf.screen[1][1].styleFlags.contains("bold"));
        buf.removeCellStyleFlag(1, 1, "bold");
        assertFalse(buf.screen[1][1].styleFlags.contains("bold"));
    }

    @Test
    void multipleStyleFlags() {
        buf.addCellStyleFlag(0, 0, "bold");
        buf.addCellStyleFlag(0, 0, "italic");
        buf.addCellStyleFlag(0, 0, "underline");
        assertTrue(buf.screen[0][0].styleFlags.contains("bold"));
        assertTrue(buf.screen[0][0].styleFlags.contains("italic"));
        assertTrue(buf.screen[0][0].styleFlags.contains("underline"));
    }

    @Test
    void removingNonExistentStyleFlagDoesNotThrow() {
        assertDoesNotThrow(() -> buf.removeCellStyleFlag(0, 0, "bold"));
    }

    // ── Cursor movement ───────────────────────────────────────────────────────

    @Test
    void cursorMovesDown() {
        buf.moveCursor("down", 1);
        assertArrayEquals(new int[]{1, 0}, buf.cursor);
    }

    @Test
    void cursorMovesRight() {
        buf.moveCursor("right", 1);
        assertArrayEquals(new int[]{0, 1}, buf.cursor);
    }

    @Test
    void cursorMovesUp() {
        buf.moveCursor("down", 3);
        buf.moveCursor("up", 2);
        assertArrayEquals(new int[]{1, 0}, buf.cursor);
    }

    @Test
    void cursorMovesLeft() {
        buf.moveCursor("right", 5);
        buf.moveCursor("left", 3);
        assertArrayEquals(new int[]{0, 2}, buf.cursor);
    }

    @Test
    void cursorMovesMultipleSteps() {
        buf.moveCursor("down", 5);
        buf.moveCursor("right", 10);
        assertArrayEquals(new int[]{5, 10}, buf.cursor);
    }

    @Test
    void cursorClampsAtTopEdge() {
        buf.moveCursor("up", 5);
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    @Test
    void cursorClampsAtLeftEdge() {
        buf.moveCursor("left", 5);
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    @Test
    void cursorClampsAtBottomEdge() {
        buf.moveCursor("down", 100);
        assertEquals(23, buf.cursor[0]);
    }

    @Test
    void cursorClampsAtRightEdge() {
        buf.moveCursor("right", 100);
        assertEquals(79, buf.cursor[1]);
    }

    // ── overwriteLineAtRow ────────────────────────────────────────────────────

    @Test
    void overwriteLineAtRow_writesChars() {
        buf.overwriteLineAtRow(0, "Hello");
        assertEquals('H', buf.screen[0][0].ch);
        assertEquals('e', buf.screen[0][1].ch);
        assertEquals('l', buf.screen[0][2].ch);
    }

    @Test
    void overwriteLineAtRow_clearsRemainingCells() {
        buf.overwriteLineAtRow(0, "Hi");
        assertNull(buf.screen[0][2].ch);
        assertNull(buf.screen[0][79].ch);
    }

    @Test
    void overwriteLineAtRow_outOfBoundsDoesNotThrow() {
        assertDoesNotThrow(() -> buf.overwriteLineAtRow(-1, "test"));
        assertDoesNotThrow(() -> buf.overwriteLineAtRow(24, "test"));
    }

    @Test
    void overwriteLineAtRow_emptyStringClearsLine() {
        buf.overwriteLineAtRow(0, "Hello");
        buf.overwriteLineAtRow(0, "");
        for (int c = 0; c < 80; c++) assertNull(buf.screen[0][c].ch);
    }

    @Test
    void overwriteLine_usesCursorRow() {
        buf.moveCursor("down", 3);
        buf.overwriteLine("Test");
        assertEquals('T', buf.screen[3][0].ch);
    }

    @Test
    void overwriteLineWithChar_fillsEntireLine() {
        buf.moveCursor("down", 1);
        buf.overwriteLineWithChar('*');
        for (int c = 0; c < 80; c++) assertEquals('*', buf.screen[1][c].ch);
    }

    // ── getLineAsString / getPartAsString ─────────────────────────────────────

    @Test
    void getLineAsString_returnsCorrectContent() {
        buf.overwriteLineAtRow(0, "Hello");
        assertTrue(buf.getLineAsString(0).startsWith("Hello"));
    }

    @Test
    void getPartAsString_returnsSubrange() {
        buf.overwriteLineAtRow(0, "Hello World");
        assertEquals("Hello", buf.getPartAsString(0, 0, 5));
    }

    @Test
    void getLineAsString_blankLineIsAllSpacesOrEmpty() {
        String line = buf.getLineAsString(0);
        assertTrue(line.isBlank());
    }

    // ── insertLine ────────────────────────────────────────────────────────────

    @Test
    void insertLine_putsContentAtRow() {
        buf.insertLine(5, "Inserted");
        assertTrue(buf.getLineAsString(5).startsWith("Inserted"));
    }

    @Test
    void insertLine_pushesTopLineToScrollback() {
        buf.overwriteLineAtRow(0, "TopLine");
        buf.insertLine(0, "New");
        assertEquals(1, ((java.util.ArrayDeque<?>) buf.scrollableBuffer).size());
    }

    @Test
    void insertLine_scrollbackRespectsMaxSize() {
        TerminalBuffer small = new TerminalBuffer(10, 3, 2);
        small.insertLine(0, "A");
        small.insertLine(0, "B");
        small.insertLine(0, "C");
        assertTrue(((java.util.ArrayDeque<?>) small.scrollableBuffer).size() <= 2);
    }

    // ── insertTextAtPosition ──────────────────────────────────────────────────

    @Test
    void insertTextAtPosition_insertsInMiddleOfLine() {
        buf.overwriteLineAtRow(0, "HelloWorld");
        buf.insertTextAtPosition(0, 5, "---");
        assertTrue(buf.getLineAsString(0).startsWith("Hello---World"));
    }

    @Test
    void insertTextAtPosition_atStartOfLine() {
        buf.overwriteLineAtRow(0, "World");
        buf.insertTextAtPosition(0, 0, "Hello ");
        assertTrue(buf.getLineAsString(0).startsWith("Hello World"));
    }

    @Test
    void insertText_usesCursorPosition() {
        buf.overwriteLineAtRow(0, "HelloWorld");
        buf.moveCursor("left", 5);
        buf.insertText("---");
        System.out.println("'" + buf.getLineAsString(0) + "'");
        assertTrue(buf.getLineAsString(0).startsWith("Hello---"));
    }

    // ── insertEmptyLineEndOfScreen ────────────────────────────────────────────

    @Test
    void insertEmptyLineEndOfScreen_bottomLineIsBlank() {
        buf.overwriteLineAtRow(23, "ShouldScroll");
        buf.insertEmptyLineEndOfScreen();
        assertTrue(buf.getLineAsString(23).isBlank());
    }

    // ── clearScreen ───────────────────────────────────────────────────────────

    @Test
    void clearScreen_blanksAllRows() {
        for (int i = 0; i < 24; i++) buf.overwriteLineAtRow(i, "data");
        buf.clearScreen();
        for (int i = 0; i < 24; i++) assertTrue(buf.getLineAsString(i).isBlank());
    }

    @Test
    void clearScreen_doesNotClearScrollback() {
        buf.insertLine(0, "scrolled");
        int sbSizeBefore = ((java.util.ArrayDeque<?>) buf.scrollableBuffer).size();
        buf.clearScreen();
        assertEquals(sbSizeBefore, ((java.util.ArrayDeque<?>) buf.scrollableBuffer).size());
    }

    // ── clearScreenAndRollBack ────────────────────────────────────────────────

    @Test
    void clearScreenAndRollBack_clearsScrollback() {
        buf.insertLine(0, "scrolled");
        buf.clearScreenAndRollBack();
        assertEquals(0, ((java.util.ArrayDeque<?>) buf.scrollableBuffer).size());
    }

    @Test
    void clearScreenAndRollBack_clearsScreen() {
        buf.overwriteLineAtRow(0, "data");
        buf.clearScreenAndRollBack();
        assertTrue(buf.getLineAsString(0).isBlank());
    }

    // ── getScreenAsString ─────────────────────────────────────────────────────

    @Test
    void getScreenAsString_hasCorrectLineCount() {
        long lines = buf.getScreenAsString().chars().filter(c -> c == '\n').count();
        assertEquals(23, lines); // 24 lines = 23 newlines
    }

    @Test
    void getScreenAsString_containsWrittenContent() {
        buf.overwriteLineAtRow(5, "FindMe");
        assertTrue(buf.getScreenAsString().contains("FindMe"));
    }

    // ── getScreenAndScrollBackAsString ────────────────────────────────────────

    @Test
    void getScreenAndScrollBackAsString_containsScrollbackContent() {
        buf.overwriteLineAtRow(0, "ScrolledOff");
        buf.insertEmptyLineEndOfScreen();
        assertTrue(buf.getScreenAndScrollBackAsString().contains("ScrolledOff"));
    }

    @Test
    void getScreenAndScrollBackAsString_scrollbackBeforeScreen() {
        buf.overwriteLineAtRow(0, "OldLine");
        buf.insertEmptyLineEndOfScreen();
        buf.overwriteLineAtRow(0, "NewLine");
        String all = buf.getScreenAndScrollBackAsString();
        assertTrue(all.indexOf("OldLine") < all.indexOf("NewLine"));
    }
}
