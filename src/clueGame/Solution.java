//Authors: Logan Caffey, Kailash Nelson

package clueGame;

public class Solution {
	private Card room;
	private Card person;
	private Card weapon;

	// Constructor 
	public Solution(Card room, Card person, Card weapon) {
        this.room = room;
        this.person = person;
        this.weapon = weapon;
    }

	public Solution() {}

	public boolean equals(Solution other){
		return other.getRoom() == room && other.getRoom() == person && other.getWeapon() == weapon;
	}
	
	//Get and set room info
	public Card getRoom() {
		return room;
	}
	public Card getPerson() {
		return person;
	}
	public Card getWeapon() {
		return weapon;
	}

	public void setRoom(Card room) {
		this.room = room;
	}
	public void setPerson(Card person) {
		this.person = person;
	}
	public void setWeapon(Card weapon) {
		this.weapon = weapon;
	}

	@Override
	public String toString(){
		return person.getName() + " in the " + room.getName() + " with a " + weapon.getName();
	}
}
