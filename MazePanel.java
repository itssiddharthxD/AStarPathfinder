package com.astar.main;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.Timer;

public class MazePanel extends JPanel implements ActionListener {
    private final int CELL_SIZE = 20;
    private final int cols = 40;
    private final int rows = 30;

    private Cell[][] grid;

    private MazeGenerator generator;
    private AStarPathfinder pathfinder;

    private Timer timer;
    private boolean isGenerating = false;
    private boolean isSolving = false;

    public MazePanel() {
        setPreferredSize(new Dimension(cols * CELL_SIZE, rows * CELL_SIZE));
        setBackground(Color.decode("#0C2C55"));
        timer = new Timer(10, this); // 10ms delay for animation
        initGrid();
    }

    public void initGrid() {
        timer.stop();
        isGenerating = false;
        isSolving = false;
        generator = null;
        pathfinder = null;

        grid = new Cell[cols][rows];
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }
        repaint();
    }

    public void generateMaze(boolean animate) {
        initGrid();
        generator = new MazeGenerator(grid);
        isGenerating = true;

        if (animate) {
            timer.setDelay(10);
            timer.start();
        } else {
            generator.generateAll();
            isGenerating = false;
            repaint();
        }
    }

    public void solveMaze(boolean animate) {
        if (isGenerating)
            return; // Wait until generated
        if (generator != null && !generator.isFinished())
            return;

        // Reset A* properties
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                grid[i][j].resetPathfinding();
            }
        }

        Cell start = grid[0][0];
        Cell end = grid[cols - 1][rows - 1];

        pathfinder = new AStarPathfinder(grid, start, end);
        isSolving = true;

        if (animate) {
            timer.setDelay(20);
            timer.start();
        } else {
            pathfinder.solveAll();
            isSolving = false;
            repaint();
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (isGenerating) {
            // Speed up generation by doing multiple steps per tick
            for (int i = 0; i < 5; i++) {
                if (!generator.isFinished()) {
                    generator.step();
                } else {
                    isGenerating = false;
                    timer.stop();
                    break;
                }
            }
            repaint();
        } else if (isSolving) {
            if (!pathfinder.isFinished()) {
                pathfinder.step();
            } else {
                isSolving = false;
                timer.stop();
            }
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Draw A* sets if solving
        if (pathfinder != null) {
            // Draw closed set
            g2d.setColor(Color.decode("#F1BA88"));
            for (Cell cell : pathfinder.getClosedSet()) {
                g2d.fillRect(cell.x * CELL_SIZE, cell.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }

            // Draw open set
            g2d.setColor(Color.decode("#78C841"));
            for (Cell cell : pathfinder.getOpenSet()) {
                g2d.fillRect(cell.x * CELL_SIZE, cell.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }

        // Draw visited cells
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                Cell cell = grid[i][j];

                if (cell.visited && (pathfinder == null
                        || (!pathfinder.getClosedSet().contains(cell) && !pathfinder.getOpenSet().contains(cell)))) {
                    g2d.setColor(Color.decode("#629FAD")); // Softer dark grey for visited
                    g2d.fillRect(i * CELL_SIZE, j * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }

        // Draw generator current head
        if (isGenerating && generator != null) {
            Cell current = generator.getCurrent();
            g2d.setColor(Color.decode("#78C841"));
            g2d.fillRect(current.x * CELL_SIZE, current.y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }

        // Draw A* final path
        if (pathfinder != null && pathfinder.isFinished() && !pathfinder.hasNoPath()) {
            g2d.setColor(Color.decode("#3E5F44")); // Soft yellow
            g2d.setStroke(new BasicStroke(CELL_SIZE / 3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            List<Cell> path = pathfinder.getFinalPath();
            for (int i = 0; i < path.size() - 1; i++) {
                Cell c1 = path.get(i);
                Cell c2 = path.get(i + 1);

                int x1 = c1.x * CELL_SIZE + CELL_SIZE / 2;
                int y1 = c1.y * CELL_SIZE + CELL_SIZE / 2;
                int x2 = c2.x * CELL_SIZE + CELL_SIZE / 2;
                int y2 = c2.y * CELL_SIZE + CELL_SIZE / 2;

                g2d.drawLine(x1, y1, x2, y2);
            }
        }

        // Draw Walls
        g2d.setColor(Color.decode("#296374"));
        g2d.setStroke(new BasicStroke(2));
        for (int i = 0; i < cols; i++) {
            for (int j = 0; j < rows; j++) {
                Cell cell = grid[i][j];
                int x = i * CELL_SIZE;
                int y = j * CELL_SIZE;

                if (cell.walls[0])
                    g2d.drawLine(x, y, x + CELL_SIZE, y); // Top
                if (cell.walls[1])
                    g2d.drawLine(x + CELL_SIZE, y, x + CELL_SIZE, y + CELL_SIZE); // Right
                if (cell.walls[2])
                    g2d.drawLine(x + CELL_SIZE, y + CELL_SIZE, x, y + CELL_SIZE); // Bottom
                if (cell.walls[3])
                    g2d.drawLine(x, y + CELL_SIZE, x, y); // Left
            }
        }

        // Draw Start and End
        if (!isGenerating && generator != null && generator.isFinished()) {
            g2d.setColor(Color.decode("#850E35"));
            g2d.fillOval(0 * CELL_SIZE + 4, 0 * CELL_SIZE + 4, CELL_SIZE - 8, CELL_SIZE - 8);

            g2d.setColor(Color.decode("#7132CA"));
            g2d.fillOval((cols - 1) * CELL_SIZE + 4, (rows - 1) * CELL_SIZE + 4, CELL_SIZE - 8, CELL_SIZE - 8);
        }
    }
}
