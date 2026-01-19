//Authors: Logan Caffey, Kailash Nelson

package clueGame;
import java.awt.BorderLayout;

import javax.swing.*;

public class ClueGame extends JFrame{

    public ClueGame(){
        super("Clue Game");

        // Init the clue game 
        Board board = Board.getInstance();
        board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
        board.initialize();
        board.deal();

        // Pregame message, should probably be changed
        JOptionPane.showMessageDialog(null, "You are Blue Human, \n Can you find the solution\nBefore the Computers?");
       
        // Create and display the hand and game control panel
        HandDisplayPanel handPanel = new HandDisplayPanel();
        getContentPane().add(handPanel, BorderLayout.EAST);
        GameControlPanel controlPanel = new GameControlPanel();
        getContentPane().add(controlPanel, BorderLayout.SOUTH);

        // Create the board section of the game 
        getContentPane().add(board, BorderLayout.CENTER);
        setSize(900, 900); // size the frame
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE); // allow it to close
        setVisible(true);
    }

    // Main method to run the entire game 
    public static void main(String[] args) {
        new ClueGame();
    }

    
}
