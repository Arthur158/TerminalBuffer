package com.terminalbuffer;

import java.util.HashSet;
import java.util.Set;

public class Cell {
    public Character ch;
    public int foregroundColor;
    public int backgroundColor;
    public Set<String> styleFlags;

    public Cell() {
        this.ch = null;
        this.foregroundColor = 0;
        this.backgroundColor = 0;
        this.styleFlags = new HashSet<>();
    }

    public Cell(Character ch, int foregroundColor, int backgroundColor, Set<String> styleFlags) {
        this.ch = ch;
        this.foregroundColor = foregroundColor;
        this.backgroundColor = backgroundColor;
        this.styleFlags = new HashSet<>(styleFlags);
    }
    
    public void setForegroundColor(int color) {
        this.foregroundColor = color;
    }

    public void setBackgroundColor(int color) {
        this.backgroundColor = color;
    }

    public void addStyleFlag(String flag) {
        this.styleFlags.add(flag);
    }

    public void removeStyleFlag(String flag) {
        this.styleFlags.remove(flag);
    }
}
