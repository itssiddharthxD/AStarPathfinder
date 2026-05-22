package com.astar.main;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;

public class MazeGenerator {
    private final Cell[][] grid;
    private final int cols;
    private final int rows;
    
    private final Stack<Cell> stack = new Stack<>();
    private Cell current;
    private final Random random = new Random();
    private boolean isFinished = false;

    public MazeGenerator(Cell[][] grid) {
        this.grid = grid;
        this.cols = grid.length;
        this.rows = grid[0].length;
        
        current = grid[0][0];
        current.visited = true;
    }
    
    public boolean isFinished() {
        return isFinished;
    }
    
    public Cell getCurrent() {
        return current;
    }

    public void step() {
        if (isFinished) return;

        Cell next = getUnvisitedNeighbor(current);
        if (next != null) {
            next.visited = true;
            stack.push(current);
            removeWalls(current, next);
            current = next;
        } else if (!stack.isEmpty()) {
            current = stack.pop();
        } else {
            isFinished = true;
        }
    }

    public void generateAll() {
        while (!isFinished) {
            step();
        }
    }

    private Cell getUnvisitedNeighbor(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();

        int x = cell.x;
        int y = cell.y;

        if (y > 0 && !grid[x][y - 1].visited) neighbors.add(grid[x][y - 1]); // Top
        if (x < cols - 1 && !grid[x + 1][y].visited) neighbors.add(grid[x + 1][y]); // Right
        if (y < rows - 1 && !grid[x][y + 1].visited) neighbors.add(grid[x][y + 1]); // Bottom
        if (x > 0 && !grid[x - 1][y].visited) neighbors.add(grid[x - 1][y]); // Left

        if (neighbors.size() > 0) {
            int r = random.nextInt(neighbors.size());
            return neighbors.get(r);
        } else {
            return null;
        }
    }

    private void removeWalls(Cell a, Cell b) {
        int dx = a.x - b.x;
        if (dx == 1) {
            a.walls[3] = false;
            b.walls[1] = false;
        } else if (dx == -1) {
            a.walls[1] = false;
            b.walls[3] = false;
        }

        int dy = a.y - b.y;
        if (dy == 1) {
            a.walls[0] = false;
            b.walls[2] = false;
        } else if (dy == -1) {
            a.walls[2] = false;
            b.walls[0] = false;
        }
    }
}
