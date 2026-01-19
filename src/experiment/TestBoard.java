// Logan Caffey

package experiment;

import java.util.HashSet;
import java.util.Set;

public class TestBoard {
	private TestBoardCell[][] grid;
	private Set<TestBoardCell> targets;
	private Set<TestBoardCell> visited;
	final static int COLS = 4;
	final static int ROWS = 4;


	public TestBoard() {
        grid = new TestBoardCell[ROWS][COLS];
        targets = new HashSet<>();
        visited = new HashSet<>();
        initializeBoard();
    }

    private void initializeBoard() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                grid[row][col] = new TestBoardCell(row, col);
            }
        }
        calcAdjacencies();
    }
	
	public void calcTargets(TestBoardCell startCell, int pathLength) {
		targets = new HashSet<TestBoardCell>();
		visited = new HashSet<TestBoardCell>();
		visited.add(startCell);
		findAllTargets(startCell, pathLength);
	}

	private void findAllTargets(TestBoardCell startCell, int pathLength){
		for (TestBoardCell cell : startCell.getAdjList()){
			if (!visited.contains(cell) && !cell.getOccupied()){
				visited.add(cell);
				if(pathLength == 1 || cell.isRoom()){
					targets.add(cell);
				}
				else{
					findAllTargets(cell,pathLength-1);
				}
				visited.remove(cell);
			}
			
		}
	}
	
	private void calcAdjacencies() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                TestBoardCell cell = grid[row][col];
                if (row > 0){
					cell.addAdjacency(grid[row-1][col]);
				}
                if (col > 0) {
					cell.addAdjacency(grid[row][col-1]);
				}
                if (row < ROWS-1){
					cell.addAdjacency(grid[row+1][col]);
				}
                if (col < COLS-1){
				 	cell.addAdjacency(grid[row][col+1]);
				}
            }
        }
    }

	public Set<TestBoardCell> getTargets() {
        return targets;
    }

    public TestBoardCell getCell(int x, int y) {
        return grid[y][x];
    }
}

