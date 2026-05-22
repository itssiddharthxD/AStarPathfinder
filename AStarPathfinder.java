package com.astar.main;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

public class AStarPathfinder {
    private final Cell[][] grid;
    private final int cols;
    private final int rows;
    
    private final Cell start;
    private final Cell end;

    private final PriorityQueue<Cell> openSet;
    private final Set<Cell> closedSet;
    
    private boolean isFinished = false;
    private boolean noPath = false;
    private List<Cell> finalPath = new ArrayList<>();

    public AStarPathfinder(Cell[][] grid, Cell start, Cell end) {
        this.grid = grid;
        this.cols = grid.length;
        this.rows = grid[0].length;
        this.start = start;
        this.end = end;
        
        openSet = new PriorityQueue<>(Comparator.comparingDouble(c -> c.fCost));
        closedSet = new HashSet<>();
        
        start.gCost = 0;
        start.hCost = heuristic(start, end);
        start.fCost = start.gCost + start.hCost;
        openSet.add(start);
    }
    
    public boolean isFinished() {
        return isFinished;
    }
    
    public boolean hasNoPath() {
        return noPath;
    }
    
    public PriorityQueue<Cell> getOpenSet() {
        return openSet;
    }
    
    public Set<Cell> getClosedSet() {
        return closedSet;
    }
    
    public List<Cell> getFinalPath() {
        return finalPath;
    }

    public void step() {
        if (isFinished) return;
        
        if (!openSet.isEmpty()) {
            Cell current = openSet.poll();
            
            if (current == end) {
                isFinished = true;
                reconstructPath(current);
                return;
            }
            
            closedSet.add(current);
            
            List<Cell> neighbors = getValidNeighbors(current);
            for (Cell neighbor : neighbors) {
                if (closedSet.contains(neighbor)) {
                    continue;
                }
                
                double tentativeGCost = current.gCost + 1; // Distance between adjacent cells is 1
                
                boolean newPathToNeighbor = false;
                if (!openSet.contains(neighbor)) {
                    newPathToNeighbor = true;
                } else if (tentativeGCost < neighbor.gCost) {
                    newPathToNeighbor = true;
                }
                
                if (newPathToNeighbor) {
                    neighbor.parent = current;
                    neighbor.gCost = tentativeGCost;
                    neighbor.hCost = heuristic(neighbor, end);
                    neighbor.fCost = neighbor.gCost + neighbor.hCost;
                    
                    // PriorityQueue doesn't automatically re-sort when elements change,
                    // so we need to remove and re-add if it was already in the set
                    openSet.remove(neighbor);
                    openSet.add(neighbor);
                }
            }
        } else {
            // No solution
            isFinished = true;
            noPath = true;
        }
    }
    
    public void solveAll() {
        while (!isFinished) {
            step();
        }
    }
    
    private void reconstructPath(Cell current) {
        finalPath.clear();
        Cell temp = current;
        finalPath.add(temp);
        while (temp.parent != null) {
            finalPath.add(temp.parent);
            temp = temp.parent;
        }
    }

    private double heuristic(Cell a, Cell b) {
        // Manhattan distance
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }
    
    private List<Cell> getValidNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();
        int x = cell.x;
        int y = cell.y;
        
        // Top
        if (!cell.walls[0] && y > 0) neighbors.add(grid[x][y - 1]);
        // Right
        if (!cell.walls[1] && x < cols - 1) neighbors.add(grid[x + 1][y]);
        // Bottom
        if (!cell.walls[2] && y < rows - 1) neighbors.add(grid[x][y + 1]);
        // Left
        if (!cell.walls[3] && x > 0) neighbors.add(grid[x - 1][y]);
        
        return neighbors;
    }
}
