//Author: Logan Caffey, Kailash Nelson

package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.Card;
import clueGame.CardType;
import clueGame.Player;

public class GameSetupTests {
	// Constants that I will use to test whether the file was loaded correctly
	public static final int LEGEND_SIZE = 11;
	public static final int NUM_ROWS = 27;
	public static final int NUM_COLUMNS = 25;
	public static final int DECK_SIZE = 21;
	public static final int WEAPONCOUNT = 6;
	public static final int ROOMCOUNT = 9;
	public static final int PLAYERCOUNT = 6;

	// NOTE: I made Board static because I only want to set it up one
	// time (using @BeforeAll), no need to do setup before each test.
	private static Board board;

	@BeforeAll
	public static void setUp() {
		// Board is singleton, get the only instance
		board = Board.getInstance();
		
	}
	
	@BeforeEach
	public void reset() {
		
		// set the file names to use my config files
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");
		// Initialize will load BOTH config files
		board.initialize();
	}

	@Test 
	public void testPlayers(){
		// Make sure correct amount of players
		assertEquals(board.getPlayers().size(), PLAYERCOUNT);

		// Make sure starting player is human
		assertTrue(board.getPlayers().get(0).isHuman());

		// Make sure other players are computers 
		for(int ind=1;ind<PLAYERCOUNT;++ind) {
			assertFalse(board.getPlayers().get(ind).isHuman());
		}
	}


	@Test 
	public void testDeck(){
		assertEquals(board.getDeck().size(), DECK_SIZE);
		
		//vars for storing counted pieces
		List<Card> cards = board.getDeck();
		int numWeapons = 0;
		int numPersons = 0;
		int numRooms = 0;
		
		// Check all cards and make sure theyre of the correct quantity 
		for(int i = 0; i < DECK_SIZE; i++){
			if(cards.get(i).getCardType() == CardType.WEAPON){
				numWeapons++;
			}
			if(cards.get(i).getCardType() == CardType.PERSON){
				numPersons++;
			}
			if(cards.get(i).getCardType() == CardType.ROOM){
				numRooms++;
			}
			
		}

		// Test for correct number of players and weapons and rooms
		assertEquals(numWeapons, WEAPONCOUNT);
		assertEquals(numPersons, PLAYERCOUNT);
		assertEquals(numRooms, ROOMCOUNT);
		
	}

	
	@Test 
	public void testDeal(){
		board.deal();
		// Check players are made
		assertEquals(board.getPlayers().size(), PLAYERCOUNT);
		// Check all cards are gone
		assertEquals(board.getDeck().size(), 0);
		
		List<Card> deltDeck = new ArrayList<>();
		int targetSize = (DECK_SIZE-3)/board.getPlayers().size();
		for(int ind=0;ind<board.getPlayers().size();++ind) {
			// Add cards to be counted
			for (Card card : board.getPlayers().get(ind).getHand()) {
				deltDeck.add(card);
			}
			// Check hand sizes are as close as possible
			int handSize = board.getPlayers().get(ind).getHand().size();
			assertTrue(handSize == targetSize || handSize == targetSize+1 );
		}
		deltDeck.add(board.getAnswer().getPerson());
		deltDeck.add(board.getAnswer().getWeapon());
		deltDeck.add(board.getAnswer().getRoom());
		
		// Check every card is used
		assertEquals(deltDeck.size(),DECK_SIZE);
		// Check for duplicates
		for (int ind=0;ind<deltDeck.size();++ind) {
			for (int secondInd=ind+1;secondInd<deltDeck.size();++secondInd) {
				assertNotEquals(deltDeck.get(ind), deltDeck.get(secondInd));
			}
		}
		for (Player player : board.getPlayers()) {
			for (Card card : player.getHand()) {
				assertFalse(player.getUnseenPeople().contains(card));
				assertFalse(player.getUnseenWeapons().contains(card));
				assertFalse(player.getUnseenRooms().contains(card));
			}
		}
			
	}

}
