//Authors: Logan Caffey, Kailash Nelson
package clueGame;

import java.awt.Graphics;
import java.awt.Color;
import java.awt.Font;

public class Room {
	private String name;
	private BoardCell centerCell;
	private BoardCell labelCell;
	private char secretPassage;

	// Constructor 
	public Room(String name) {
		this.name = name;
		secretPassage='0';
	}

	// Draw the room titles 
	public void draw(Graphics g,int cellWidth,int cellHeight){
		if (name.equals("Unused") || name.equals("Walkway")){
			return; //do nothing if unsused space
		}
		g.setFont(new Font("Serif", Font.PLAIN, (int)(.5*cellWidth))); // set font
		g.setColor(Color.BLUE); 
		g.drawString(name,labelCell.getCol()*cellWidth,labelCell.getRow()*cellHeight); // draw label at room center
	}


	// Getters and Setters 
	public BoardCell getCenterCell(){
		return this.centerCell; 
	}
	
	public void setCenterCell(BoardCell centerCell) {
		this.centerCell = centerCell;
	}

	public BoardCell getLabelCell(){
		return this.labelCell;
	}
	
	public void setLabelCell(BoardCell labelCell){
		this.labelCell = labelCell;
	}

	public String getName() {
		return this.name;
	}
	
	public char getSecretPassage() {
		return secretPassage;
	}
	
	public void setSecretPassage(char secretPassage) {
		this.secretPassage = secretPassage;
	}

}
