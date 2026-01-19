//Authors: Logan Caffey, Kailash Nelson

package clueGame;

import java.util.HashSet;
import java.util.Set;
import java.awt.Graphics;
import java.awt.Color;


public class BoardCell {
	private int row;
	private int col;
	private Set<BoardCell> adjList;
	private boolean isRoom;
	private boolean isOccupied;
	private char initial;
	private DoorDirection doorDirection;
	private boolean roomLabel;
	private boolean roomCenter;
	private char secretPassage;
	private boolean inRange;

	/*
	 * BoardCell constructor that takes row, column, and initial
	 */
	public BoardCell(int row, int col, char initial) {
		this.row = row;
		this.col = col;
		this.initial = initial;
		adjList = new HashSet<>();
		isRoom=false;
		isOccupied=false;
		roomCenter=false;
		roomLabel=false;
		doorDirection=DoorDirection.NONE;
		inRange = false; 
	}

	
	public void draw(Graphics g,int cellWidth,int cellHeight){

		if(!inRange){
			switch(initial)	{

			//color and place cell depending on specified initial
			case 'W':	
				g.setColor(Color.yellow);
				g.fillRect(col * cellWidth, row * cellHeight ,cellWidth,cellHeight);
				g.setColor(Color.black);
				g.drawRect(col * cellWidth, row * cellHeight ,cellWidth,cellHeight);
				break;
			case 'X':
				g.setColor(Color.black);
				g.fillRect(col * cellWidth, row * cellHeight ,cellWidth,cellHeight);
				break;
			default:
				g.setColor(Color.gray);
				g.fillRect(col * cellWidth, row * cellHeight ,cellWidth,cellHeight);
				break;
			}
		}else{
			g.setColor(Color.pink);
				g.fillRect(col * cellWidth, row * cellHeight ,cellWidth,cellHeight);
				g.setColor(Color.black);
				g.drawRect(col * cellWidth, row * cellHeight ,cellWidth,cellHeight);
		}
		

			g.setColor(Color.blue);
			switch(doorDirection){
				case LEFT:
					g.fillRect(col * cellWidth, row * cellHeight,cellWidth / 5,cellHeight);
					break;
				case RIGHT:
					g.fillRect((col * cellWidth) + (int)(cellWidth/1.2), row * cellHeight,cellWidth,cellHeight);
					break;
				case DOWN:
					g.fillRect(col * cellWidth, (row * cellHeight) + (int)(cellHeight/1.2) ,cellWidth, cellHeight);
					break;
				case UP:
					g.fillRect(col * cellWidth, row * cellHeight ,cellWidth, cellHeight / 5);
					break;
				default:
					break;

		}


	}
	
	public void setinRange(boolean inRange){
		this.inRange = inRange;
	}

	// Adds an adjacent cell to the adjacency list
	public void addAdjacency(BoardCell cell) {
		this.adjList.add(cell);
	}

	// Returns the adjacency list for this cell
	public Set<BoardCell> getAdjList() {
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

	// Sets whether a cell is a doorway
	public void setDoorway(DoorDirection doorDirection) {
		this.doorDirection=doorDirection;
	}

	// Returns whether a cell is a doorway
	public boolean isDoorway() {
		return doorDirection!=DoorDirection.NONE;
	}

	// Returns the direction that the door leads
	public DoorDirection getDoorDirection() {
		return doorDirection;
	}

	// Returns True if a boardcell is a walkway
	public boolean isWalkway(){
		return this.initial == 'W';
	}

	// Set a room as a label
	public void setRoomLabel() {
		this.roomLabel = true;
	}

	// Return if a room is a label
	public boolean isLabel() {
		return roomLabel;
	}

	// Set room as the room center
	public void setRoomCenter() {
		this.roomCenter = true;
	}

	// Return whether the room is the center
	public boolean isRoomCenter() {
		return roomCenter;
	}

	// Set Cell to be a secret passage 
	public void setSecretPassage(char secretPassage) {
		this.secretPassage = secretPassage;
	}

	// Return the secret path initial
	public char getSecretPassage() {
		return secretPassage;
	}

	// Get the row of the Cell
	public int getRow() {
		return row;
	}

	// Get the column of the Cell
	public int getCol() {
		return col;
	}

	// Return the cell label
	public char getInitial() {
		return initial;
	}


}