error id: file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java:com/terminalbuffer/TerminalBuffer#deleteLineAtRow#
file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java
empty definition using pc, found symbol in pc: com/terminalbuffer/TerminalBuffer#deleteLineAtRow#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 5104
uri: file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java
text:
```scala
package com.terminalbuffer;

import java.util.Queue;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.stream.Collectors;

public class TerminalBuffer {
    public int width;
    public int height;
    public int scrollableMaxSize;

    public Cell[][] screen;
    public Queue<Cell[]> scrollableBuffer;
    public int[] cursor;

    public TerminalBuffer(int width, int height, int scrollableMaxSize) {
        this.width = width;
        this.height = height;
        this.scrollableMaxSize = scrollableMaxSize;

        this.screen = new Cell[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                screen[r][c] = new Cell();
            }
        }

        this.scrollableBuffer = new ArrayDeque<>();
        this.cursor = new int[]{0, 0};  
    }

    public void setCellForegroundColor(int row, int col, int color) {
        screen[row][col].setForegroundColor(color);
    }

    public void setCellBackgroundColor(int row, int col, int color) {
        screen[row][col].setBackgroundColor(color);
    }

    public void addCellStyleFlag(int row, int col, String flag) {
        screen[row][col].addStyleFlag(flag);
    }

    public void removeCellStyleFlag(int row, int col, String flag) {
        screen[row][col].removeStyleFlag(flag);
    }

    //change this so it keeps in mind if its too far up etc
    public void moveCursor(String direction, int amount) {
        int newRow = cursor[0];
        int newCol = cursor[1];
        switch (direction) {
            case "up":
                newRow -= amount;
                break;
            case "down":
                newRow += amount;
                break;
            case "left":
                newCol -= amount;
                break;
            case "right":
                newCol += amount;
                break;
        }

        cursor[0] = Math.max(0, Math.min(height - 1, newRow));
        cursor[1] = Math.max(0, Math.min(width - 1, newCol));
    }

    public void overwriteLineAtRow(int row, String newLine) {
        if (row < 0 || row >= height) return; // out of bounds
        char[] chars = newLine.toCharArray();
        for (int c = 0; c < width; c++) {
            if (c < chars.length) {
                screen[row][c].ch = chars[c];
            } else {
                screen[row][c].ch = null; // clear remaining cells if newLine is shorter
            }
        }
        cursor[1] = Math.min(chars.length, width - 1);
    }


    public void insertLine(int row, String newLine) {
        scrollableBuffer.offer(screen[0]);
        for (int i = row - 1; i >= 0; i--) {
            screen[i] = screen[i + 1];
        }
        overwriteLineAtRow(row, newLine);
    }

    public void insertTextAtPosition(int row, int column, String text) {
        // makes the full text of that line
        String lhs = Arrays.stream(Arrays.copyOfRange(screen[row], 0, column))
            .map(cell -> cell.ch == null ? "" : String.valueOf(cell.ch))
            .collect(Collectors.joining());
        String rhs = Arrays.stream(Arrays.copyOfRange(screen[row], column + 1, width))
            .map(cell -> cell.ch == null ? "" : String.valueOf(cell.ch))
            .collect(Collectors.joining());
        String newLine = lhs + text + rhs;

        // overwrite current line
        String firstChunk = newLine.length() > width ? newLine.substring(0, width) : newLine;
        newLine = newLine.length() > width ? newLine.substring(width) : "";
        overwriteLineAtRow(row, firstChunk);

        // wrapping mechanism
        int currentRow = row + 1;
        while (!newLine.isEmpty() && currentRow < height) {
            String chunk = newLine.length() > width ? newLine.substring(0, width) : newLine;
            newLine = newLine.length() > width ? newLine.substring(width) : "";
            insertLine(currentRow, chunk);
            currentRow++;
        }
    }

    public void deleteLinesAtRow(int row) {
        if (scrollableBuffer.isEmpty()) {
            for (int i = height; i >= row; i--) {
                screen[i] = screen[i + 1];
            }
            overwriteLineAtRow(height - 1, "");
        } else {
            for (int i = 1; i <= row; i++) {
                screen[i] = screen[i - 1];
            }
            screen[0] = scrollableBuffer.remove();
        }
    }


    // Actual functions to be used:
    public void overwriteLine(String newLine) {
        overwriteLineAtRow(cursor[0], newLine);
    }

    public void insertText(String text) {
        insertTextAtPosition(cursor[0], cursor[1], text);
    }

    public void overwriteLineWithChar(char ch) {
        overwriteLineAtRow(cursor[0], String.valueOf(ch).repeat(width));
    }

    public void insertEmptyLineEndOfScreen() {
        insertLine(height - 1, "");
    }

    public void clearScreen() {
        for (int i = 0; i < height; i++) {
            overwriteLineAtRow(i, "");
        }
    }

    public void clearScreenAndRollBack() {
        clearScreen();
        for (int i = 0; i < height; i++) {
            deleteLine@@AtRow(row);
        }
    }
    
        
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: com/terminalbuffer/TerminalBuffer#deleteLineAtRow#