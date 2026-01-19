package tests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import clueGame.Board;
import clueGame.BoardCell;

public class BoardAdjTargetTest{
	// We make the Board static because we can load it one time and 
	// then do all the tests. 
	private static Board board;

	@BeforeAll
	public static void setUp() {
		// Board is singleton, get the only instance
		board = Board.getInstance();
		// set the file names to use my config files
		board.setConfigFiles("ClueLayout.csv", "ClueSetup.txt");		
		// Initialize will load config files 
		board.initialize();
	}

	// Ensure that player does not move around within room
	// These cells are LIGHT ORANGE on the planning spreadsheet
	@Test
	public void testAdjacenciesRooms()
	{
		// Test the pool room with its single door
		Set<BoardCell> testList = board.getAdjList(5, 11);
		assertEquals(1, testList.size());
		assertTrue(testList.contains(board.getCell(7, 14)));

		// Test the trophy room with its secret entrance 
		testList = board.getAdjList(22, 16);
		assertEquals(2, testList.size());
		assertTrue(testList.contains(board.getCell(19, 15)));
		assertTrue(testList.contains(board.getCell(4,20)));

		// Test the library 
		testList = board.getAdjList(13, 19);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(13,20)));
		assertTrue(testList.contains(board.getCell(14,19)));
		assertTrue(testList.contains(board.getCell(11,21)));
	}


	// Ensure door locations include their rooms and also additional walkways
	// These cells are LIGHT ORANGE on the planning spreadsheet
	@Test
	public void testAdjacencyDoor()
	{
		// Test Library Door
		Set<BoardCell> testList = board.getAdjList(13, 19);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(14, 19)));
		assertTrue(testList.contains(board.getCell(11, 21)));

	}

	// Test a variety of walkway scenarios
	// These tests are Dark Orange on the planning spreadsheet
	@Test
	public void testAdjacencyWalkways()
	{
		// Bottom of board walkway test
		Set<BoardCell> testList = board.getAdjList(26, 15);
		assertEquals(3, testList.size());
		assertTrue(testList.contains(board.getCell(26, 14)));
		assertTrue(testList.contains(board.getCell(26, 16)));
		assertTrue(testList.contains(board.getCell(25, 15)));

		// Test near a door but not adjacent
		testList = board.getAdjList(18, 13);
		assertEquals(4, testList.size());
		assertTrue(testList.contains(board.getCell(18, 14)));
		assertTrue(testList.contains(board.getCell(17, 13)));
		assertTrue(testList.contains(board.getCell(18, 12)));
		assertTrue(testList.contains(board.getCell(19, 13)));


		// Test adjacent to walkways -
		testList = board.getAdjList(6, 0);
		assertEquals(1, testList.size());
		assertTrue(testList.contains(board.getCell(6, 1)));

		// Test next to closet
		testList = board.getAdjList(1, 6);
		assertEquals(0, testList.size());

	}

	@Test
	public void testTargetsInRooms() {
		// test a roll of 1
		board.calcTargets(board.getCell(2,4), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(0, targets.size());

		// test a roll of 3
		board.calcTargets(board.getCell(0,22), 3);
		targets= board.getTargets();
		assertEquals(0, targets.size());

		// test a roll of 6
		board.calcTargets(board.getCell(26,24), 6);
		targets= board.getTargets();
		assertEquals(0, targets.size());
	}

	@Test
	public void testTargetsAtDoor() {
		// test a roll of 1, at door
		board.calcTargets(board.getCell(18,20), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(3, targets.size());
		assertTrue(targets.contains(board.getCell(17, 20)));
		assertTrue(targets.contains(board.getCell(18,19)));	
		assertTrue(targets.contains(board.getCell(22,22)));	

		// test a roll of 3
		board.calcTargets(board.getCell(22, 2), 3);
		targets= board.getTargets();
		assertEquals(5, targets.size());
		assertTrue(targets.contains(board.getCell(4,2)));
		assertTrue(targets.contains(board.getCell(15,4)));
		assertTrue(targets.contains(board.getCell(13,6)));	
		assertTrue(targets.contains(board.getCell(14,7)));
		assertTrue(targets.contains(board.getCell(16,7)));
	}

	@Test
	public void testTargetsInWalkway() {
		// test a roll of 1
		board.calcTargets(board.getCell(18,13), 1);
		Set<BoardCell> targets= board.getTargets();
		assertEquals(4, targets.size());
		assertTrue(targets.contains(board.getCell(17,13)));
		assertTrue(targets.contains(board.getCell(19,13)));
		assertTrue(targets.contains(board.getCell(18,14)));
		assertTrue(targets.contains(board.getCell(18,12)));

		// test a roll of 6
		board.calcTargets(board.getCell(6,0), 6);
		targets= board.getTargets();
		assertEquals(1, targets.size());
		assertTrue(targets.contains(board.getCell(6,6)));
	}

	@Test
	// test to make sure occupied locations do not cause problems
	public void testTargetsOccupied() {
		// test a roll of 6 blocked in a hallway
		board.getCell(6,5).setOccupied(true);
		board.calcTargets(board.getCell(6,0), 6);
		board.getCell(6,5).setOccupied(false);
		Set<BoardCell> targets = board.getTargets();
		assertEquals(0, targets.size());


		// we want to make sure we can get into a room, even if flagged as occupied
		board.getCell(13,19).setOccupied(true);
		board.calcTargets(board.getCell(14,19), 2);
		board.getCell(13,19).setOccupied(false);
		targets= board.getTargets();
		assertEquals(3, targets.size());
		assertTrue(targets.contains(board.getCell(13,20)));

		// check leaving a room with a blocked doorway
		board.getCell(13,19).setOccupied(true);
		board.calcTargets(board.getCell(11,21), 2);
		board.getCell(13,19).setOccupied(false);
		targets= board.getTargets();
		assertEquals(1, targets.size());
		assertTrue(targets.contains(board.getCell(14,20)));

	}
}
