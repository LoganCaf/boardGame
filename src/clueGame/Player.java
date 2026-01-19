//Authors: Logan Caffey, Kailash Nelson

package clueGame;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.Graphics;
import java.awt.Color;

public abstract class Player {
	private String name;
	private String color;
	private int row;
	private int column;
	private Boolean isHuman;
	private List<Card> hand;
	private List<Card> unseenWeapons;
	private List<Card> unseenPeople;
	private List<Card> unseenRooms;
	protected Random rand = new Random();
	protected static Board board = Board.getInstance();
	private boolean lost = false;
	private boolean called = false;

	protected Player(String name, String color, boolean isHuman) {
		this.name = name;
		this.color = color;
		this.isHuman = isHuman;
		hand = new ArrayList<>();
		unseenWeapons = new ArrayList<>();
		unseenPeople = new ArrayList<>();
		unseenRooms = new ArrayList<>();
	}

	public void draw(Graphics g,int cellWidth,int cellHeight){
		if(lost){
			return;
		}
		try{
			g.setColor(((Color)Color.class.getField(color).get(null)));
			g.fillOval(column*cellWidth, row*cellHeight, cellWidth, cellHeight);
		}
		catch(Exception e){
			System.err.println(color + " is an invalid color");
		}
	}

	/**
	 * fills list of all unseen cards with all possible cards
	 */
	public void initializeUnseenCards(List<Card> allCards) {
		for (Card card : allCards) {
			switch(card.getCardType()) {
			case ROOM:
				unseenRooms.add(card);
				break;
			case PERSON:
				unseenPeople.add(card);
				break;
			default:
				unseenWeapons.add(card);
				break;
			}
		}
	}

	// Disprove suggestions returns a disproved card
	public Card disproveSuggestion(Card room, Card person, Card weapon) {
		if(lost){
			return null;
		}
		ArrayList<Card> options = new ArrayList<>();
		for (Card card : hand) {
			if (card == room || card == person || card == weapon) {
				options.add(card);
			}
		}
		if(options.isEmpty()) {
			return null;
		}
		else {
			return options.get(rand.nextInt(options.size()));
		}
	}

	// Move player to given boardcell
	public void move(BoardCell dest){
		row = dest.getRow();
		column = dest.getCol();
		board.repaint();
	}

	// if card has been seen remove from unseen list
	public void markCardAsSeen(Card card) {
		switch(card.getCardType()) {
		case ROOM:
			unseenRooms.remove(card);
			break;
		case PERSON:
			unseenPeople.remove(card);
			break;
		default:
			unseenWeapons.remove(card);
			break;
		}

	}

	public void setCalled(boolean called){
		this.called = called;
	}

	public boolean getCalled(){
		return called;
	}

	public void lost(){
		lost = true;
	}
	public boolean getLost(){
		return lost;
	}

	// Getters and Setters
	public void addCard(Card card){
		hand.add(card);
		markCardAsSeen(card);
	}

	public String getName(){
		return name;
	}

	public int getColumn(){
		return column;
	}

	public int getRow(){
		return row;
	}

	public boolean isHuman() {
		return isHuman;
	}

	public List<Card> getHand() {
		return hand;
	}


	public List<Card> getUnseenWeapons() {
		return unseenWeapons;
	}
	public List<Card> getUnseenPeople() {
		return unseenPeople;
	}
	public List<Card> getUnseenRooms() {
		return unseenRooms;
	}

	public void setColumn(int column){
		this.column = column;
	}

	public void setRow(int row){
		this.row = row;
	}
}
