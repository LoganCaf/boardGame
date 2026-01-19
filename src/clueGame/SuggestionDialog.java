package clueGame;
import javax.swing.*;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.*;

public class SuggestionDialog extends JDialog {
    private static Board board = Board.getInstance();
    private boolean isAccusation;
    private JComboBox<String> roomBox;
    private JComboBox<String> personBox;
    private JComboBox<String> weaponBox;
    private String room;
    private String person;
    private String weapon;
    private boolean canceled = true;
    private static JFrame frm = null;
    


    public SuggestionDialog(boolean isAccusation){
        super(frm,"name", true);
        this.isAccusation = isAccusation;

        // Set window
        setLayout(new GridLayout(4, 1));
        setSize(400,400);

        JLabel roomLabel = new JLabel("Current Room: ");
        add(roomLabel);
        
        // Check if accusation or suggestion
        if(isAccusation){
            
            List<String> roomOptions = getOptions(CardType.ROOM);
            roomBox = new JComboBox<>(roomOptions.toArray(new String[roomOptions.size()]));
            add(roomBox);
        }
        else{
            setTitle("Make a Suggestion");
            add(new JTextField(board.getHumanRoom()));
        }
       
        // Def lists for storing relevant cards
        List<String> playerOptions = getOptions(CardType.PERSON);
        List<String> weaponOptions = getOptions(CardType.WEAPON);

        // Create label fields 
        JLabel personLabel = new JLabel("Person: ");
        JLabel weaponLabel = new JLabel("Weapon: ");

        // Create buttons
        JButton submitButton = new JButton("Submit!");
        submitButton.addActionListener(new submitClicked());
        JButton cancelButton = new JButton("Cancel!");  
        cancelButton.addActionListener(new cancelClicked());

        // Create dropdownboxes
        weaponBox = new JComboBox<String>(weaponOptions.toArray(new String[weaponOptions.size()]));
        personBox = new JComboBox<String>(playerOptions.toArray(new String[playerOptions.size()]));
        
        // Add all the elements
        add(personLabel);
        add(personBox);
        add(weaponLabel);
        add(weaponBox);
        add(submitButton);
        add(cancelButton);

        setVisible(true);
       
        }

        private class submitClicked implements ActionListener{
            public void actionPerformed(ActionEvent e){
                SwingWorker sw1 = new SwingWorker() { 
                    // Method 
                    @Override
                    protected String doInBackground() throws Exception { 

                        canceled = false;
                        
                        if (isAccusation){
                            room = roomBox.getSelectedItem().toString();
                        }
                        else{
                            room = board.getHumanRoom();
                        }
        
                        person = personBox.getSelectedItem().toString();
                        weapon = weaponBox.getSelectedItem().toString();

                        setVisible(false);
        
                        return "Finished Execution"; 
                    } 
                };
                sw1.execute();
            }
        }

        private class cancelClicked implements ActionListener{
            public void actionPerformed(ActionEvent e){
                SwingWorker sw1 = new SwingWorker() { 
                    // Method 
                    @Override
                    protected String doInBackground() throws Exception { 
                        canceled = true;
                        setVisible(false);
        
                        return "Finished Execution"; 
                    } 
                };
                sw1.execute();
            }
        }

            List<String> getOptions(CardType type){
            List<String> options = new ArrayList<>();
            for(Card card : board.getAllCards()){
                if(card.getCardType() == type){
                    options.add(card.getName());
                }
            }
            return options;
        }

        public String getRoom(){
            return room;
        }
        public String getPerson(){
            return person;
        }
        public String getWeapon(){
            return weapon;
        }
        public boolean getCanceled(){
            return canceled;
        }

        @Override
        public String toString(){
            return getPerson() + " in the " + getRoom() + " with a " + getWeapon();
        }
}
