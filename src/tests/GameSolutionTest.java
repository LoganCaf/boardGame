package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.Card;
import clueGame.CardType;

public class GameSolutionTest {

    private static Board board;
    Card goodRoom = new Card("goodRoom",CardType.ROOM);
	Card goodPerson = new Card("goodPerson",CardType.PERSON);
	Card goodWeapon = new Card("goodWeapon",CardType.WEAPON);
	Card badRoom = new Card("badRoom",CardType.ROOM);
	Card badPerson = new Card("badPerson",CardType.PERSON);
	Card badWeapon = new Card("badWeapon",CardType.WEAPON);

	@BeforeAll
	public static void setUp() {
		// Board is singleton, get the only instance
		board = Board.getInstance();
		// set the file names to use my config files
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		board.initialize();
	}

    @Test
    public void testAccusations(){
    	board.setAnswer(goodRoom,goodPerson,goodWeapon);
    	assertTrue(board.checkAccusation(goodRoom,goodPerson,goodWeapon));
    	assertFalse(board.checkAccusation(badRoom,goodPerson,goodWeapon));
    	assertFalse(board.checkAccusation(goodRoom,badPerson,goodWeapon));
    	assertFalse(board.checkAccusation(goodRoom,goodPerson,badWeapon));
    }

    @Test
    public void testdDisproveSuggestion(){
    	board.getPlayers().get(0).addCard(badPerson);
    	board.getPlayers().get(1).addCard(badWeapon);
    	board.getPlayers().get(2).addCard(badRoom);
    	board.getPlayers().get(0).addCard(goodPerson);
    	board.getPlayers().get(2).addCard(goodWeapon);
    	board.getPlayers().get(2).addCard(goodRoom);
    	
    	// check 1 option
    	assertEquals(board.getPlayers().get(0).disproveSuggestion(goodRoom,goodPerson,goodWeapon),goodPerson);
    	// check no options
    	assertEquals(board.getPlayers().get(1).disproveSuggestion(goodRoom,goodPerson,goodWeapon),null);
    	
    	// check two options and 1 other
    	int[] seens = {0,0,0};
    	for (int i=0;i<100;++i) {
    		Card out = board.getPlayers().get(2).disproveSuggestion(goodRoom,goodPerson,goodWeapon);
    		if(out == goodWeapon) {
    			seens[0]=1;
    		}
    		else if (out == goodRoom) {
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

    @Test
    public void testHandleSuggertion(){
        board.getPlayers().get(0).addCard(badPerson);
    	board.getPlayers().get(1).addCard(badWeapon);
    	board.getPlayers().get(2).addCard(badRoom);
    	
    	board.setTurn(1);
    	assertEquals(board.handleSuggertion(goodRoom,goodPerson,goodWeapon),null);
		
    	board.getPlayers().get(2).addCard(goodPerson);
    	board.setTurn(2);
    	assertEquals(board.handleSuggertion(goodRoom,goodPerson,goodWeapon),null);
    	
    	board.getPlayers().get(0).addCard(goodRoom);
    	board.setTurn(2);
    	assertEquals(board.handleSuggertion(goodRoom,goodPerson,goodWeapon),goodRoom);
    	
    	board.getPlayers().get(1).addCard(goodWeapon);
    	board.setTurn(0);
    	assertEquals(board.handleSuggertion(goodRoom,goodPerson,goodWeapon),goodWeapon);
    	
    	
    }
    

}
