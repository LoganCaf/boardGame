//Author: Kailash Nelson, Logan Caffey

package experiment;

import java.util.HashSet;
import java.util.Set;

public class TestBoardCell {
    private Set<TestBoardCell> adjList;
    private boolean isRoom;
    private boolean isOccupied;

    public TestBoardCell(int row, int col) {
        this.adjList = new HashSet<>();
        isRoom=false;
        isOccupied=false;
    }

      // Adds an adjacent cell to the adjacency list
      public void addAdjacency(TestBoardCell cell) {
        this.adjList.add(cell);
    }

    // Returns the adjacency list for this cell
    public Set<TestBoardCell> getAdjList() {
        return this.adjList; //Return the Adjacency 
    }

    // Sets whether this cell is part of a room
    public void setRoom(boolean isRoom) {
        this.isRoom = isRoom;
    }

    // Returns whether this cell is part of a room
    public boolean isRoom() {
        return this.isRoom;
    }

    // Sets whether this cell is occupied
    public void setOccupied(boolean isOccupied) {
        this.isOccupied = isOccupied;
    }

    // Returns whether this cell is occupied
    public boolean getOccupied() {
        return this.isOccupied;
    }
}