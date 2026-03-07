error id: file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java
file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java
### com.thoughtworks.qdox.parser.ParseException: syntax error @[45,35]

error in qdox parser
file content:
```java
offset: 1200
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
                grid[r][c] = new Cell();
            }
        }

        this.cursor = new int[]{0, 0};  // (0, 0)
    }

    public setCellForegroundColor(int row, int col, int color) {
        grid[row][col].setForegroundColor(color);
    }

    public setCellBackgroundColor(int row, int col, int color) {
        grid[row][col].setBackgroundColor(color);
    }

    public addCellStyleFlag(int row, int col, String flag) {
        grid[row][col].addStyleFlag(flag);
    }

    public removeCellStyleFlag(int row, int col, String flag) {
        grid[row][col].removeStyleFlag(flag);
    }

    public moveCursorByN(direction,@@ n) {
        int newRow = cursor[0];
        int newCol = cursor[1];
        switch (direction) {
            case "up":
                newRow -= n;
                break;
            case "down":
                newRow += n;
                break;
            case "left":
                newCol -= n;
                break;
            case "right":
                newCol += n;
                break;
        }
        // Clamp to bounds
        cursor[0] = Math.max(0, Math.min(height - 1, newRow));
        cursor[1] = Math.max(0, Math.min(width - 1, newCol));
    }
}

```

```



#### Error stacktrace:

```
com.thoughtworks.qdox.parser.impl.Parser.yyerror(Parser.java:2025)
	com.thoughtworks.qdox.parser.impl.Parser.yyparse(Parser.java:2147)
	com.thoughtworks.qdox.parser.impl.Parser.parse(Parser.java:2006)
	com.thoughtworks.qdox.library.SourceLibrary.parse(SourceLibrary.java:232)
	com.thoughtworks.qdox.library.SourceLibrary.parse(SourceLibrary.java:190)
	com.thoughtworks.qdox.library.SourceLibrary.addSource(SourceLibrary.java:94)
	com.thoughtworks.qdox.library.SourceLibrary.addSource(SourceLibrary.java:89)
	com.thoughtworks.qdox.library.SortedClassLibraryBuilder.addSource(SortedClassLibraryBuilder.java:162)
	com.thoughtworks.qdox.JavaProjectBuilder.addSource(JavaProjectBuilder.java:174)
	scala.meta.internal.mtags.JavaMtags.indexRoot(JavaMtags.scala:49)
	scala.meta.internal.metals.SemanticdbDefinition$.foreachWithReturnMtags(SemanticdbDefinition.scala:99)
	scala.meta.internal.metals.Indexer.indexSourceFile(Indexer.scala:560)
	scala.meta.internal.metals.Indexer.$anonfun$reindexWorkspaceSources$3(Indexer.scala:691)
	scala.meta.internal.metals.Indexer.$anonfun$reindexWorkspaceSources$3$adapted(Indexer.scala:688)
	scala.collection.IterableOnceOps.foreach(IterableOnce.scala:630)
	scala.collection.IterableOnceOps.foreach$(IterableOnce.scala:628)
	scala.collection.AbstractIterator.foreach(Iterator.scala:1313)
	scala.meta.internal.metals.Indexer.reindexWorkspaceSources(Indexer.scala:688)
	scala.meta.internal.metals.MetalsLspService.$anonfun$onChange$2(MetalsLspService.scala:936)
	scala.runtime.java8.JFunction0$mcV$sp.apply(JFunction0$mcV$sp.scala:18)
	scala.concurrent.Future$.$anonfun$apply$1(Future.scala:691)
	scala.concurrent.impl.Promise$Transformation.run(Promise.scala:500)
	java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1144)
	java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:642)
	java.base/java.lang.Thread.run(Thread.java:1583)
```
#### Short summary: 

QDox parse error in file://<WORKSPACE>/src/main/java/com/terminalbuffer/TerminalBuffer.java