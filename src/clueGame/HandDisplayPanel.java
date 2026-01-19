//Authors: Logan Caffey, Kailash Nelson

package clueGame;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EtchedBorder;
import javax.swing.border.TitledBorder;

public class HandDisplayPanel extends JPanel {
    private static Board board = Board.getInstance();
    private static HandDisplayPanel handDisplayPanel = null;
   
    // Hand display constuctor that runs the panel update method
    public HandDisplayPanel() {
        super();
        handDisplayPanel = this;
        updatePanel();
    }


    // Method to create a panel based on the cardtype passed to it 
    public JPanel createPanel(CardType type) {
        JPanel panel = new JPanel();
        panel.setBorder(new TitledBorder(new EtchedBorder(), type.toString()));
        panel.setLayout(new GridLayout(4, 1));
        panel.add(new JLabel("Hand:"));
        JPanel handPanel = new JPanel();
        handPanel.setLayout(new GridLayout(0, 1));
        for(Card card : board.getPlayers().get(0).getHand()){
            if (card.getCardType() == type){
                handPanel.add(new JTextField(card.getName()));
            }
        }

        // Switch to Create a list of unseen types depending on the type of room passed
        List<Card> unseens;
        switch (type) {
            case PERSON:
                unseens = board.getPlayers().get(0).getUnseenPeople();
                break;
            case ROOM:
                unseens = board.getPlayers().get(0).getUnseenRooms();
                break;
            default:
                unseens = board.getPlayers().get(0).getUnseenWeapons();
                break;
        }

        // Create panel to hold cards
        panel.add(handPanel);
        panel.add(new JLabel("Seen:"));
        JPanel seenPanel = new JPanel();
        seenPanel.setLayout(new GridLayout(0, 1));

        // Add each card panel to the main panel
        for(Card card : board.getAllCards()){
            if (card.getCardType() == type && !unseens.contains(card) && !board.getPlayers().get(0).getHand().contains(card)){
                seenPanel.add(new JTextField(card.getName()));
            }
        }
        panel.add(seenPanel);
        return panel;
    }



    // Update the panel by redrawing each type
    public void updatePanel() {
        setLayout(new GridLayout(3, 1));
        removeAll();
        JPanel panel = createPanel(CardType.PERSON);
        add(panel);
        panel = createPanel(CardType.ROOM);
        add(panel);
        panel = createPanel(CardType.WEAPON);
        add(panel);
        revalidate();
        repaint();
    }

    // Main method to display the hand of cards
    public static void main(String[] args) {
        board = Board.getInstance();
        board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
        board.initialize();
        board.deal();
        HandDisplayPanel panel = new HandDisplayPanel(); // create the panel
        JFrame frame = new JFrame(); // create the frame
        frame.setContentPane(panel); // put the panel in the frame
        frame.setSize(200, 750); // size the frame
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // allow it to close
        frame.setVisible(true);
    }

    public static HandDisplayPanel getInstance(){
		return handDisplayPanel;
	}

}