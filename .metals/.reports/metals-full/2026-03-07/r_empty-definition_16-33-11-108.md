error id: file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java:_empty_/Cell#
file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java
empty definition using pc, found symbol in pc: _empty_/Cell#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 603
uri: file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java
text:
```scala
package com.terminalbuffer;

import java.util.HashSet;

public class TerminalBuffer {
    public int width;
    public int height;
    public int scrollableMaxSize;

    public Cell[][] grid;
    public int[] cursor;

    public TerminalBuffer(int width, int height, int scrollableMaxSize) {
        this.width = width;
        this.height = height;
        this.scrollableMaxSize = scrollableMaxSize;

        // Array.fill equivalent
        this.grid = new Cell[height][width];
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                grid[r][c] = new @@Cell();
            }
        }

        this.cursor = new int[]{0, 0};  // (0, 0)
    }
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: _empty_/Cell#