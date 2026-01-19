//Authors: Logan Caffey, Kailash Nelson

package clueGame;

public class Card {
	private String cardName;
	private CardType cardType;
	
	public Card(String name, CardType type) {
		cardName = name;
		cardType = type;
	}

	public CardType getCardType(){
		return cardType;
	}

	public String getName(){
		return cardName;
	}

	@Override
	public String toString() {
		return "Card [cardName=" + cardName + ", cardType=" + cardType + "]";
	}
	
	

}
