package com.astar.main;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Main {
	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			JFrame frame = new JFrame("Maze Generator & A* Pathfinder");
			frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			frame.setLayout(new BorderLayout());

			MazePanel mazePanel = new MazePanel();
			frame.add(mazePanel, BorderLayout.CENTER);

			JPanel controlPanel = new JPanel();
			controlPanel.setLayout(new FlowLayout());

			JButton btnGenerate = new JButton("Generate Maze");
			btnGenerate.setFocusable(false);

			JButton btnSolve = new JButton("Solve Maze");
			btnSolve.setFocusable(false);

			JCheckBox chkAnimate = new JCheckBox("Animate", true);

			btnGenerate.addActionListener(e -> mazePanel.generateMaze(chkAnimate.isSelected()));
			btnSolve.addActionListener(e -> mazePanel.solveMaze(chkAnimate.isSelected()));

			controlPanel.add(btnGenerate);
			controlPanel.add(btnSolve);
			// controlPanel.add(chkAnimate);

			frame.add(controlPanel, BorderLayout.SOUTH);

			frame.pack();
			frame.setLocationRelativeTo(null);
			frame.setVisible(true);
			frame.setResizable(false);

			// Generate initial maze
			mazePanel.generateMaze(chkAnimate.isSelected());
		});
	}
}
