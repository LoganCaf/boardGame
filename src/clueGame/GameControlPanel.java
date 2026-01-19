//Authors: Logan Caffey, Kailash Nelson

package clueGame;

import java.awt.AWTEvent;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;
import javax.swing.*;

public class GameControlPanel extends JPanel {
	private static Board board;
	private static JTextField guess;
	private JTextField playerTurn;
	private JTextField guessOutcome;
	private JTextField roll;
	private static GameControlPanel controlPanel = null;

	// Game control panel constructor
	public GameControlPanel() {
		super();
		controlPanel = this;

		// Init board and player info
		board = Board.getInstance();
		guess = new JTextField("No Guess");
		playerTurn = new JTextField(board.getCurrplayer().getName());
		guessOutcome = new JTextField("No Guess Outcome");
		roll = new JTextField();

		// Create and setup main panel for subpanels
		setLayout(new GridLayout(2, 0));
		JPanel panel = createTopPanel();
		add(panel);
		panel = createBottomPanel();
		add(panel);
		update();

	}

	public void update(){
		setRoll(board.getDice());
		setGuessOutcome();
		setGuess();
		setPlayerTurn(board.getCurrplayer().getName());
	}

	// Create the top panel, which displays current player, roll and, accuse
	private JPanel createTopPanel() {
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(1, 4));

		// Init sides of panel
		JPanel leftInfo = new JPanel();
		JPanel rightInfo = new JPanel();

		// construct top panel left and right layout
		leftInfo.setLayout(new GridLayout(2, 1));
		rightInfo.setLayout(new GridLayout(1, 2));

		// Add current player display
		leftInfo.add(new JLabel("Current Player"));
		leftInfo.add(playerTurn);

		// Add the roll display
		rightInfo.add(new JLabel("Roll"));
		rightInfo.add(roll);

		// Create and add the next and accuse buttons
		JButton leftButton = new JButton("Next Player");
		leftButton.addActionListener(new nextClicked());
		JButton rightButton = new JButton("Accuse!");
		rightButton.addActionListener(new accuseClicked());

		// Add all the elements to the panel
		panel.add(leftButton);
		panel.add(rightButton);
		panel.add(leftInfo);
		panel.add(rightInfo);
		return panel;
	}

	// Code to create the bottom panel, which displays the guess result and the
	// guess
	private JPanel createBottomPanel() {

		// Init main panel
		JPanel panel = new JPanel();
		panel.setLayout(new GridLayout(0, 2));

		// Init left panel with guess result
		JPanel leftPanel = new JPanel();
		leftPanel.setLayout(new GridLayout(1, 0));
		leftPanel.setBorder(new TitledBorder(new EtchedBorder(), "Guess Result"));
		leftPanel.add(guessOutcome);

		// Init right panel with guess
		JPanel rightPanel = new JPanel();
		rightPanel.setLayout(new GridLayout(1, 0));
		rightPanel.setBorder(new TitledBorder(new EtchedBorder(), "Guess"));
		rightPanel.add(guess);

		// Add subpanels to panel
		panel.add(rightPanel);
		panel.add(leftPanel);

		return panel;

	}

	// Background listener last that checks if the board is clicked and prompts user
	// if
	private class nextClicked implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			SwingWorker sw1 = new SwingWorker() {
				// Method
				@Override
				protected String doInBackground() throws Exception {

					// Defining what thread will do here
					if (board.nextClicked()) {
						JOptionPane.showMessageDialog(null, "You need to move first");
					} else {
						update();
						board.repaint();
					}

					return "Finished Execution";
				}
			};
			sw1.execute();
		}
	}

	private class accuseClicked implements ActionListener {
		public void actionPerformed(ActionEvent e) {
			short result;
			SuggestionDialog dialog = null;
			if(board.getHumanMoved() || !board.isCurrHuman()){
				result = 1;
			}
			else{
				dialog = new SuggestionDialog(true);
				result = board.accuseClicked(dialog);
			}
			
					
			switch (result) {
				case 1:
					JOptionPane.showMessageDialog(null, "You can only accuse at the start of your turn");
					break;
				case 2:
					JOptionPane.showMessageDialog(null, "You LOOSE. Your Accusation was: " + dialog.toString());
					endGame();
					break;
				case 3:
					JOptionPane.showMessageDialog(null, "You WIN!!! Your Accusation was: " + dialog.toString());
					endGame();
					break;
				default:
					break;
			}
		}
	}
	
	private void endGame(){
		((JFrame)SwingUtilities.getWindowAncestor(this)).dispose();
	}
	

	// main for displaying testing code, currently unneccasry
	public static void main(String[] args) {
		GameControlPanel panel = new GameControlPanel(); // create the panel
		JFrame frame = new JFrame(); // create the frame
		frame.setContentPane(panel); // put the panel in the frame
		frame.setSize(750, 180); // size the frame
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
		frame.setVisible(true);

		// public static void main(String[] args) {
		// GameControlPanel panel = new GameControlPanel(); // create the panel
		// JFrame frame = new JFrame(); // create the frame
		// frame.setContentPane(panel); // put the panel in the frame
		// frame.setSize(750, 180); // size the frame
		// frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
		// frame.setVisible(true);

		panel.setPlayerTurn("Col. Mustard");
		panel.setGuess();
		panel.setGuessOutcome();
		panel.setRoll(board.getDice());
	}
	// panel.setPlayerTurn("Col. Mustard");
	// panel.setGuess( "I have no guess!");
	// panel.setGuessOutcome( "So you have nothing?");
	// panel.setRoll("2");
	// }

	public void setGuess() {
		if (board.getSuggestionCard() == null){
			guess.setText("No Guess");
		}
		else{
			guess.setText(board.getLastGuess().toString());
		}
	}

	public void setPlayerTurn(String playerTurn) {
		this.playerTurn.setText(playerTurn);
	}

	public void setGuessOutcome() {
		if (board.getSuggestionCard() == null){
			guess.setText("No New Clue");
		}
		else if(board.getGuessDisproven()){
			guessOutcome.setText("Suggestion Disproved by: " + board.getDisprovedName() + " with: " + board.getSuggestionCard());
		}
		else{
			guessOutcome.setText("No New Clue");
		}
	}

	public void setRoll(int roll) {
		this.roll.setText(String.valueOf(roll));
	}

	public static GameControlPanel getInstance(){
		return controlPanel;
	}

}
