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

    @Test
    void gridIsCorrectSize() {
        assertEquals(24, buf.grid.length);
        assertEquals(80, buf.grid[0].length);
    }

    @Test
    void allCellsInitialized() {
        for (var row : buf.grid) {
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

    @Test
    void setCellForegroundColor() {
        buf.setCellForegroundColor(0, 0, 9);
        assertEquals(9, buf.grid[0][0].foregroundColor);
    }

    @Test
    void setCellBackgroundColor() {
        buf.setCellBackgroundColor(2, 5, 3);
        assertEquals(3, buf.grid[2][5].backgroundColor);
    }

    @Test
    void addAndRemoveCellStyleFlag() {
        buf.addCellStyleFlag(1, 1, "bold");
        assertTrue(buf.grid[1][1].styleFlags.contains("bold"));
        buf.removeCellStyleFlag(1, 1, "bold");
        assertFalse(buf.grid[1][1].styleFlags.contains("bold"));
    }

    @Test
    void cursorMovesDown() {
        buf.moveCursor("down");
        assertArrayEquals(new int[]{1, 0}, buf.cursor);
    }

    @Test
    void cursorMovesRight() {
        buf.moveCursor("right");
        assertArrayEquals(new int[]{0, 1}, buf.cursor);
    }

    @Test
    void cursorClampsAtTopEdge() {
        buf.moveCursor("up"); // already at row 0
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    @Test
    void cursorClampsAtLeftEdge() {
        buf.moveCursor("left"); // already at col 0
        assertArrayEquals(new int[]{0, 0}, buf.cursor);
    }

    @Test
    void cursorClampsAtBottomEdge() {
        for (int i = 0; i < 30; i++) buf.moveCursor("down"); // way past height 24
        assertEquals(23, buf.cursor[0]);
    }

    @Test
    void cursorClampsAtRightEdge() {
        for (int i = 0; i < 100; i++) buf.moveCursor("right"); // way past width 80
        assertEquals(79, buf.cursor[1]);
    }
}
