package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.BoardCell;
import clueGame.Card;
import clueGame.CardType;
import clueGame.ComputerPlayer;
import clueGame.Room;
import clueGame.Solution;

public class ComputerAITest {
   private Board board;
    private ComputerPlayer computerPlayer;

    @BeforeEach
    public void setUp() {
        board = Board.getInstance();
        board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
        board.initialize();
        
        computerPlayer = (ComputerPlayer) board.getPlayers().get(1);

        // Method to simulate the player having seen all cards except for two weapons and two people
        
        for (Card seenCard : board.getAllCards()) {
        	if (seenCard.getName().equals("Library")) {
        		computerPlayer.addCard(seenCard); // Assuming Library is seen
        	}
        }

    }

    @Test
    public void testSuggestions() {
       
		// Simulate entering a room
        Card goodRoom = board.getAnswer().getRoom();
        
        
        for (int i=0;i<100;++i) {
        	Solution suggestion = computerPlayer.createSuggestion(goodRoom);
        	assertTrue(computerPlayer.getUnseenWeapons().contains(suggestion.getWeapon()));
            assertTrue(computerPlayer.getUnseenPeople().contains(suggestion.getPerson()));
            assertEquals(goodRoom, suggestion.getRoom());
    	}
        
        for (Card seenCard : board.getAllCards()) {
        	if (!seenCard.getName().equals("Bill") && !seenCard.getName().equals("Pipe")) {
        		computerPlayer.addCard(seenCard); 
        	}
        }
        
        for (int i=0;i<100;++i) {
        	Solution suggestion = computerPlayer.createSuggestion(goodRoom);
        	assertTrue(suggestion.getWeapon().getName().equals("Pipe"));
            assertTrue(suggestion.getPerson().getName().equals("Bill"));
            assertEquals(goodRoom, suggestion.getRoom());
    	}
    }


    @Test
    public void testSelectUnseenRoomTarget() {
        Set<BoardCell> targets = new HashSet<>();

        // make new cells
        BoardCell diningRoom = new BoardCell(0, 0, 'D');
        diningRoom.setRoom(true);
        BoardCell library = new BoardCell(1, 1, 'L'); //seen
        library.setRoom(true);
        BoardCell walkway = new BoardCell(1, 2, 'W'); // Walkway, not a room
        BoardCell walkway2 = new BoardCell(1, 3, 'W'); // Walkway, not a room
        
        //test no rooms
        targets.add(walkway);
        targets.add(walkway2);
        int[] seens = {0,0,0};
    	for (int i=0;i<100;++i) {
    		BoardCell selectedTarget = computerPlayer.selectTarget(targets);
    		if(selectedTarget == walkway) {
    			seens[0]=1;
    		}
    		else if (selectedTarget == walkway2) {
    			seens[1]=1;
    		}
    		else {
    			seens[2]=1;
    		}
    	}
    	assertEquals(seens[0],1);
    	assertEquals(seens[1],1);
    	assertEquals(seens[2],0);
    	
    	//test unseen room
        targets.add(diningRoom);
        targets.add(library);
        
        for (int i=0;i<100;++i) {
        	BoardCell selectedTarget = computerPlayer.selectTarget(targets);
            assertEquals(diningRoom, selectedTarget);
    	}
        

    }

    @Test
    public void testSelectRandomTargetWhenNoUnseenRoom() {
        Set<BoardCell> targets = new HashSet<>();
        BoardCell library = new BoardCell(0, 0, 'L'); // Seen
        library.setRoom(true);
        BoardCell walkway = new BoardCell(1, 1, 'W'); // Walkway, not a room

        targets.add(library);
        targets.add(walkway);

        int[] seens = {0,0,0};
    	for (int i=0;i<100;++i) {
    		BoardCell selectedTarget = computerPlayer.selectTarget(targets);
    		if(selectedTarget == library) {
    			seens[0]=1;
    		}
    		else if (selectedTarget == walkway) {
    			seens[1]=1;
    		}
    		else {
    			seens[2]=1;
    		}
    	}
    	assertEquals(seens[0],1);
    	assertEquals(seens[1],1);
    	assertEquals(seens[2],0);
    }
}
