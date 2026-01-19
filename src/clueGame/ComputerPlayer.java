//Authors: Logan Caffey, Kailash Nelson

package clueGame;

import java.util.HashSet;
import java.util.Set;

public class ComputerPlayer extends Player {

	// Constructor 
	public ComputerPlayer(String name, String color) {
		super(name, color, false);
	}

	public Object[] play(Set<BoardCell> targets){
		if(getLost()){
			return new Object[]{null,false};
		}
		
		// //use a solution
		// if (board.getLastSolution() != null){
		// 	if (getUnseenRooms().contains(board.getLastSolution().getRoom())){
		// 		if(!getUnseenPeople().contains(board.getLastSolution().getPerson()) && !getUnseenWeapons().contains(board.getLastSolution().getWeapon())){
		// 			getUnseenRooms().remove(board.getLastSolution().getRoom());
		// 		}
		// 	}
		// 	else if (getUnseenPeople().contains(board.getLastSolution().getPerson())){
		// 		if(!getUnseenWeapons().contains(board.getLastSolution().getWeapon())){
		// 			getUnseenPeople().remove(board.getLastSolution().getPerson());
		// 		}
		// 	}
		// 	else if (getUnseenWeapons().contains(board.getLastSolution().getWeapon())){
		// 		getUnseenWeapons().remove(board.getLastSolution().getWeapon());
		// 	}
		// }
		
		//create accusation
		
		if (!board.getGuessDisproven() && board.getLastGuess() != null){
			
			if (getUnseenRooms().contains(board.getLastGuess().getRoom())){
				return new Object[]{board.getLastGuess(), true};
			}
			else if(getUnseenRooms().size() <= 4) {
				return new Object[]{new Solution(getUnseenRooms().get(rand.nextInt(getUnseenRooms().size())),board.getLastGuess().getPerson(),board.getLastGuess().getWeapon()), true};
			}
			
			//remember cards
			for (Card card : getUnseenPeople()){
				if (card != board.getLastGuess().getPerson()){
					getUnseenPeople().remove(card);
				}
			}
			for (Card card : getUnseenWeapons()){
				if (card != board.getLastGuess().getWeapon()){
					getUnseenWeapons().remove(card);
				}
			}

		}
		if (getUnseenWeapons().size() + getUnseenPeople().size() + getUnseenRooms().size() <= 5){
			return new Object[]{createSuggestion(getUnseenRooms().get(rand.nextInt(getUnseenRooms().size()))), true};
		}
		//move
		else{
			BoardCell target = selectTarget(targets);
			move(target);
			if(target.isRoom()){
				return new Object[]{createSuggestion(translateCellToCard(target)), false};
			}
			return new Object[]{null,false};
		}
	}

	public Solution createSuggestion(Card currentRoom) {
		// Filter unseen weapons and people
		
		Card weapon = null;
		Card person = null;

		// Check and randomly select a weapon
		weapon = getUnseenWeapons().get(rand.nextInt(getUnseenWeapons().size()));

		// Check and randomly select a person

		person = getUnseenPeople().get(rand.nextInt(getUnseenPeople().size()));

		// Create and return the suggestion
		return new Solution(currentRoom, person, weapon);
	}


	// Select which targets the computer is able to acces
	public BoardCell selectTarget(Set<BoardCell> targets) {
		
		// Hold new target calc in var
		Set<BoardCell> newTargets = new HashSet<>();
		for (BoardCell cell : targets) {
			if (cell.isRoom() && getUnseenRooms().contains(translateCellToCard(cell))) {
				newTargets.add(cell);
			}
		}
		if (!newTargets.isEmpty()) {
			targets = newTargets;
		}
		
		int randInd = rand.nextInt(targets.size());
		int i = 0;
		for (BoardCell cell : targets) {
			if (i==randInd) {
				return cell;
			}
			++i;
		}
		return null;
		
	}

	public Card translateCellToCard(BoardCell cell) {
		// Check if the cell represents a room
		if (!cell.isRoom()) {
			return null; 
		}

		// Check if there's a Card in the seenCards that matches the room name
		for (Card card : getUnseenRooms()) {
			if (card.getCardType() == CardType.ROOM && card.getName().equals(board.getRoomMap().get(cell.getInitial()).getName())) {
				return card; // The room has been seen
			}
		}

		return null;
	}

}
