package com.astar.main;

public class Cell {
    public final int x;
    public final int y;

    // Walls: Top, Right, Bottom, Left
    public boolean[] walls = {true, true, true, true};

    // Properties for maze generation
    public boolean visited = false;

    // Properties for A* pathfinding
    public double gCost = 0;
    public double hCost = 0;
    public double fCost = 0;
    public Cell parent = null;
    
    public Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void resetPathfinding() {
        gCost = 0;
        hCost = 0;
        fCost = 0;
        parent = null;
    }
}
