error id: file://<WORKSPACE>/src/test/java/com/terminalbuffer/CellTest.java:_empty_/Cell#ch#
file://<WORKSPACE>/src/test/java/com/terminalbuffer/CellTest.java
empty definition using pc, found symbol in pc: _empty_/Cell#ch#
empty definition using semanticdb
empty definition using fallback
non-local guesses:

offset: 257
uri: file://<WORKSPACE>/src/test/java/com/terminalbuffer/CellTest.java
text:
```scala
package com.terminalbuffer;

import org.junit.jupiter.api.Test;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;

class CellTest {

    @Test
    void defaultCellIsEmpty() {
        Cell cell = new Cell();
        assertNull(cell.@@ch);
        assertEquals(0, cell.foregroundColor);
        assertEquals(0, cell.backgroundColor);
        assertTrue(cell.styleFlags.isEmpty());
    }

    @Test
    void cellStoresValues() {
        var flags = new HashSet<String>();
        flags.add("bold");
        Cell cell = new Cell('A', 1, 2, flags);
        assertEquals('A', cell.ch);
        assertEquals(1, cell.foregroundColor);
        assertEquals(2, cell.backgroundColor);
        assertTrue(cell.styleFlags.contains("bold"));
    }
}

```


#### Short summary: 

empty definition using pc, found symbol in pc: _empty_/Cell#ch#