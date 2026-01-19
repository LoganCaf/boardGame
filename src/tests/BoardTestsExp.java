//Authors: Logan Caffey and Kailash Nelson

package tests;

import java.util.Set;

import org.junit.Assert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import experiment.TestBoard;
import experiment.TestBoardCell;

public class BoardTestsExp {
	TestBoard board;
	
	@BeforeEach
	public void setup() {
		board = new TestBoard();
	}
	
	@Test
	public void testAdjacency() {
		//test top left cell
		TestBoardCell cell = board.getCell(0,0);
		Set<TestBoardCell> testSet = cell.getAdjList();
		Assert.assertTrue(testSet.contains(board.getCell(1,0)));
		Assert.assertTrue(testSet.contains(board.getCell(0,1)));
		Assert.assertEquals(2, testSet.size());
		
		//test bottom right cell
		cell = board.getCell(3,3);
		testSet = cell.getAdjList();
		Assert.assertTrue(testSet.contains(board.getCell(3,2)));
		Assert.assertTrue(testSet.contains(board.getCell(2,3)));
		Assert.assertEquals(2, testSet.size());
		
		//test right edge
		cell = board.getCell(1,3);
		testSet = cell.getAdjList();
		Assert.assertTrue(testSet.contains(board.getCell(0,3)));
		Assert.assertTrue(testSet.contains(board.getCell(2,3)));
		Assert.assertTrue(testSet.contains(board.getCell(1,2)));
		Assert.assertEquals(3, testSet.size());
		
		//test left edge
		cell = board.getCell(3,0);
		testSet = cell.getAdjList();
		Assert.assertTrue(testSet.contains(board.getCell(3,1)));
		Assert.assertTrue(testSet.contains(board.getCell(2,0)));
		Assert.assertEquals(2, testSet.size());
		
		//test middle
		cell = board.getCell(2,2);
		testSet = cell.getAdjList();
		Assert.assertTrue(testSet.contains(board.getCell(2,1)));
		Assert.assertTrue(testSet.contains(board.getCell(2,3)));
		Assert.assertTrue(testSet.contains(board.getCell(1,2)));
		Assert.assertTrue(testSet.contains(board.getCell(3,2)));
		Assert.assertEquals(4, testSet.size());
	}
	
	@Test
	public void testTargetsNormal() {
		//test top left moves 3
		TestBoardCell cell = board.getCell(0, 0);
		board.calcTargets(cell, 3);
		Set<TestBoardCell> targets =  board.getTargets();
		Assert.assertEquals(6, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(3,0)));
		Assert.assertTrue(targets.contains(board.getCell(2,1)));
		Assert.assertTrue(targets.contains(board.getCell(1,0)));
		Assert.assertTrue(targets.contains(board.getCell(0,1)));
		Assert.assertTrue(targets.contains(board.getCell(1,2)));
		Assert.assertTrue(targets.contains(board.getCell(0,3)));
		
		//test middle moves 2
		cell = board.getCell(2,2);
		board.calcTargets(cell, 2);
		targets =  board.getTargets();
		Assert.assertEquals(6, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0,2)));
		Assert.assertTrue(targets.contains(board.getCell(1,1)));
		Assert.assertTrue(targets.contains(board.getCell(1,3)));
		Assert.assertTrue(targets.contains(board.getCell(2,0)));
		Assert.assertTrue(targets.contains(board.getCell(3,1)));
		Assert.assertTrue(targets.contains(board.getCell(3,3)));
		
		//test middle moves 3
		cell = board.getCell(1,2);
		board.calcTargets(cell, 3);
		targets =  board.getTargets();
		Assert.assertEquals(8, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0,0)));
		Assert.assertTrue(targets.contains(board.getCell(0,2)));
		Assert.assertTrue(targets.contains(board.getCell(1,1)));
		Assert.assertTrue(targets.contains(board.getCell(1,3)));
		Assert.assertTrue(targets.contains(board.getCell(2,0)));
		Assert.assertTrue(targets.contains(board.getCell(2,2)));
		Assert.assertTrue(targets.contains(board.getCell(3,1)));
		Assert.assertTrue(targets.contains(board.getCell(3,3)));
		
		//right edge moves 1
		cell = board.getCell(3,1);
		board.calcTargets(cell, 1);
		targets =  board.getTargets();
		Assert.assertEquals(3, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(3,0)));
		Assert.assertTrue(targets.contains(board.getCell(2,1)));
		Assert.assertTrue(targets.contains(board.getCell(3,2)));
		
		//bottom edge moves 4
		cell = board.getCell(2,3);
		board.calcTargets(cell, 4);
		targets =  board.getTargets();
		Assert.assertEquals(7, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0,3)));
		Assert.assertTrue(targets.contains(board.getCell(0,1)));
		Assert.assertTrue(targets.contains(board.getCell(1,0)));
		Assert.assertTrue(targets.contains(board.getCell(1,2)));
		Assert.assertTrue(targets.contains(board.getCell(2,1)));
		Assert.assertTrue(targets.contains(board.getCell(3,0)));
		Assert.assertTrue(targets.contains(board.getCell(3,2)));
		
		//bottom edge moves 5
		cell = board.getCell(2,3);
		board.calcTargets(cell, 5);
		targets =  board.getTargets();
		Assert.assertEquals(8, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0,0)));
		Assert.assertTrue(targets.contains(board.getCell(0,2)));
		Assert.assertTrue(targets.contains(board.getCell(1,1)));
		Assert.assertTrue(targets.contains(board.getCell(1,3)));
		Assert.assertTrue(targets.contains(board.getCell(2,0)));
		Assert.assertTrue(targets.contains(board.getCell(2,2)));
		Assert.assertTrue(targets.contains(board.getCell(3,1)));
		Assert.assertTrue(targets.contains(board.getCell(3,3)));
		
		//bottom right corner moves 6
		cell = board.getCell(3,3);
		board.calcTargets(cell, 6);
		targets =  board.getTargets();
		Assert.assertEquals(7, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(0,0)));
		Assert.assertTrue(targets.contains(board.getCell(0,2)));
		Assert.assertTrue(targets.contains(board.getCell(1,1)));
		Assert.assertTrue(targets.contains(board.getCell(1,3)));
		Assert.assertTrue(targets.contains(board.getCell(2,0)));
		Assert.assertTrue(targets.contains(board.getCell(2,2)));
		Assert.assertTrue(targets.contains(board.getCell(3,1)));
	}
	
	@Test
	public void testTargetsMixed() {
		// Set cell as occupied, mark another cell as a room
		board.getCell(0, 2).setOccupied(true);
        board.getCell(1, 2).setRoom(true);

		// Pick starting Cell with a dice roll target of 3
		TestBoardCell cell = board.getCell(0, 3);
        board.calcTargets(cell, 3);
        Set<TestBoardCell> targets = board.getTargets(); //store possible targets
        Assert.assertEquals(3, targets.size());

		// Verify that the room cell is included in the targets
		Assert.assertTrue(targets.contains(board.getCell(1, 2)));

		// Verify that the targets include other valid cells
		Assert.assertTrue(targets.contains(board.getCell(2, 2)));
		Assert.assertTrue(targets.contains(board.getCell(3, 3)));

		// Verify that the occupied cell is not included in the targets
		Assert.assertFalse(targets.contains(board.getCell(0, 2)));

        // Second case
        // Set cell as occupied, mark another cell as a room
		board.getCell(1, 1).setOccupied(true);
        board.getCell(2, 2).setRoom(true);

		// Pick starting Cell with a dice roll target of 4
		cell = board.getCell(0, 1);
        board.calcTargets(cell, 4);
        targets = board.getTargets(); //store possible targets
        Assert.assertEquals(2, targets.size());

		// Verify that the room cell is included in the targets
		Assert.assertTrue(targets.contains(board.getCell(3,0)));

		// Verify that the targets include other valid cells
		Assert.assertTrue(targets.contains(board.getCell(2,1)));

		// Verify that the occupied cell is not included in the targets
		Assert.assertFalse(targets.contains(board.getCell(1, 1)));
	}
	
	@Test
	public void testTargetsRoom() {
		 // Set 1,1 to be a room 
         board.getCell(1, 1).setRoom(true);
         // Starting Cell as 0,0
         TestBoardCell startCell = board.getCell(0, 0);
         board.calcTargets(startCell, 6); //dice roll of 6
         Set<TestBoardCell> targets = board.getTargets(); //store targets 
         //Assert the room is a target and the player should stop moving
         Assert.assertTrue(targets.contains(board.getCell(1, 1)));
         Assert.assertTrue(targets.contains(board.getCell(2, 2)));
         Assert.assertTrue(targets.contains(board.getCell(3, 3)));
         Assert.assertTrue(targets.contains(board.getCell(0,2)));
         Assert.assertTrue(targets.contains(board.getCell(1,3)));
         Assert.assertTrue(targets.contains(board.getCell(2,0)));
         Assert.assertTrue(targets.contains(board.getCell(3, 1)));
         // Ensure that the size of the targets set is exactly 3
         Assert.assertEquals(7, targets.size());

         // Second Case
         startCell = board.getCell(0, 1);
         board.calcTargets(startCell, 3); //dice roll of 3
         targets = board.getTargets(); //store targets 
         // Assert the room is a target and the player should stop moving
         Assert.assertTrue(targets.contains(board.getCell(2, 2)));
         Assert.assertTrue(targets.contains(board.getCell(1,3)));
         Assert.assertTrue(targets.contains(board.getCell(2,0)));
         Assert.assertTrue(targets.contains(board.getCell(1,1)));
         // Ensure that the size of the targets set is exactly 1 since entering a room stops movement
         Assert.assertEquals(4, targets.size());
     }
	
	@Test
	public void testTargetsOccupied() {
		board.getCell(1, 0).setOccupied(true);

		TestBoardCell startCell = board.getCell(0,0); //starting cell
		board.calcTargets(startCell, 2);
		Set<TestBoardCell> targets = board.getTargets();
		
		Assert.assertEquals(2, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(1,1)));
		Assert.assertTrue(targets.contains(board.getCell(0,2)));

        // Second Case
        board.getCell(0, 1).setOccupied(true);

		startCell = board.getCell(0,2); //starting cell
		board.calcTargets(startCell, 1);
		targets = board.getTargets();
		Assert.assertEquals(2, targets.size());
		Assert.assertTrue(targets.contains(board.getCell(1,2)));
		Assert.assertTrue(targets.contains(board.getCell(0,3)));
	}
        
}
