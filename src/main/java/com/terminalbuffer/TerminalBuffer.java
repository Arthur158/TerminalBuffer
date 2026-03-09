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
        while (scrollableBuffer.size() > scrollableMaxSize) {
            ((ArrayDeque<Cell[]>) scrollableBuffer).poll();
        }
        for (int i = 0; i < row; i++) {
            screen[i] = screen[i + 1];
        }
        // clear the row first so insertTextAtPosition starts fresh
        overwriteLineAtRow(row, "");
        insertTextAtPosition(row, 0, newLine);
    }

    public String getPartAsString(int row, int start, int end) {
        return Arrays.stream(Arrays.copyOfRange(screen[row], start, end))
            .map(cell -> cell.ch == null ? "" : String.valueOf(cell.ch))
            .collect(Collectors.joining());
    }


    public void insertTextAtPosition(int row, int column, String text) {
        String lhs = getPartAsString(row, 0, column);
        String rhs = getPartAsString(row, column, width);
        String newLine = lhs + text + rhs;

        String firstChunk = newLine.length() > width ? newLine.substring(0, width) : newLine;
        newLine = newLine.length() > width ? newLine.substring(width) : "";
        overwriteLineAtRow(row, firstChunk);

        int currentRow = row + 1;
        while (!newLine.isEmpty() && currentRow < height) {
            String chunk = newLine.length() > width ? newLine.substring(0, width) : newLine;
            newLine = newLine.length() > width ? newLine.substring(width) : "";
            overwriteLineAtRow(currentRow, chunk);
            currentRow++;
        }
    }

    public void deleteLineAtRow(int row) {
        if (scrollableBuffer.isEmpty()) {
            for (int i = row; i < height - 1; i++) {
                screen[i] = screen[i + 1];
            }
            screen[height - 1] = new Cell[width];
            for (int c = 0; c < width; c++) screen[height - 1][c] = new Cell();
        } else {
            for (int i = row; i > 0; i--) {
                screen[i] = screen[i - 1];
            }
            screen[0] = ((ArrayDeque<Cell[]>) scrollableBuffer).pollLast();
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
        for (int i = 0; i < height && !scrollableBuffer.isEmpty(); i++) {
            screen[i] = ((ArrayDeque<Cell[]>) scrollableBuffer).pollLast();
        }
    }

    public String getLineAsString(int row) {
        return getPartAsString(row, 0, width);
    }

    public String getScreenAsString() {
        String[] lines = new String[height];
        for (int i = 0; i < height; i++) {
            lines[i] = getLineAsString(i);
        }
        return String.join("\n", lines);
    }

    public String getScreenAndScrollBackAsString() {
        if (scrollableBuffer.isEmpty())return getScreenAsString();
        String[] lines = new String[scrollableBuffer.size()];
        int i = 0;
        for (Cell[] line : (ArrayDeque<Cell[]>) scrollableBuffer) {
            lines[i++] = Arrays.stream(line)
                .map(cell -> cell.ch == null ? "" : String.valueOf(cell.ch))
                .collect(Collectors.joining());
        }
        return String.join("\n", lines) + "\n" + getScreenAsString();
    }

    public void resize(int newWidth, int newHeight) {
        String combined = getScreenAndScrollBackAsString();

        this.width = newWidth;
        this.height = newHeight;
        this.screen = new Cell[newHeight][newWidth];
        for (int r = 0; r < newHeight; r++) {
            for (int c = 0; c < newWidth; c++) {
                screen[r][c] = new Cell();
            }
        }
        this.scrollableBuffer = new ArrayDeque<>();
        this.cursor = new int[]{0, 0};

        String[] allLines = combined.split("\n", -1);
        int lastNonBlank = allLines.length - 1;
        while (lastNonBlank > 0 && allLines[lastNonBlank].isBlank()) lastNonBlank--;

        for (int i = lastNonBlank; i >= 0; i--) {
            System.arraycopy(screen, 0, screen, 1, newHeight - 1);
            screen[0] = new Cell[newWidth];
            for (int c = 0; c < newWidth; c++) screen[0][c] = new Cell();
            insertTextAtPosition(0, 0, allLines[i].trim());
        }
    }
}
