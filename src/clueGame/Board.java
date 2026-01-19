//Authors: Logan Caffey, Kailash Nelson

package clueGame;


import java.io.*;
import java.util.*;
import javax.swing.*;
import javax.swing.JPanel;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;



public class Board extends JPanel {
	private static Board theInstance = new Board();
	private BoardCell[][] grid;
	private Set<BoardCell> targets;
	private Set<BoardCell> visited;
	private int numRows;
	private int numColumns;
	private String layoutConfigFile;
	private String setupConfigFile;
	private Map<Character, Room> roomMap;
	private List<Card> deck;
	private List<Card> allCards;
	private List<Player> players;
	private Solution theAnswer;
	private int currTurn;
	private boolean humanMoved;
	private int dice;
	private Solution lastGuess;
	private boolean guessDisproven = true;
	private Solution lastSolution;
	private String suggestionCard = null;
	private String disprovedName;
	Random rand = new Random();

	/**
	 * Constructor is private to ensure only one can be created
	 */
	private Board() {
		super();
		targets = new HashSet<>();
		visited = new HashSet<>();
		roomMap = new HashMap<>();
	}
	/**
	 * This method returns the only Board
	 * @return
	 */
	public static Board getInstance() {
		return theInstance;
	}

	/*
	 * Initialize the board (since we are using singleton pattern)
	 */
	public void initialize(){
		deck = new ArrayList<>();
		allCards = new ArrayList<>();
		players = new ArrayList<>();
		theAnswer = new Solution();
		addMouseListener(new clickListener());
		currTurn=0;
		try {
			loadSetupConfig();
			loadLayoutConfig();
		} catch (Exception e) {
			e.getMessage();
		}
		calcAdjacencies();
		for (Player player : players) {
			player.initializeUnseenCards(allCards);
		}

		//give players a random start
		int randCol;
		int randRow;
		for (Player player : players){
			do{
			randCol = rand.nextInt(numColumns);
			randRow = rand.nextInt(numRows);
			} while(grid[randRow][randCol].getInitial() != 'W' || grid[randRow][randCol].getOccupied() == true);
			player.setColumn(randCol);
			player.setRow(randRow);
		}

		dice = rand.nextInt(6) + 1;
		calcTargets(grid[players.get(currTurn).getRow()][players.get(currTurn).getColumn()], dice);
		humanMoved = false;
		if(targets.isEmpty()){
			humanMoved = true;
		}
	}

	/*
	 * Paint component creates the graphical boardcells, Players, and room titles
	 */
	@Override
	public void paintComponent(Graphics g){
		super.paintComponent(g);

		int cellHeight = (theInstance.getHeight()) / numRows;
		int cellWidth = (theInstance.getWidth()) / numColumns;
		
		for (int col=0;col<numColumns;++col){
			for (int row=0;row<numRows;++row){
				grid[row][col].draw(g,cellWidth,cellHeight);
			}
		}

		for (Player player : players){
			player.draw(g,cellWidth,cellHeight);
		}

		for (char key : roomMap.keySet()){
			roomMap.get(key).draw(g,cellWidth,cellHeight);
		}
	}

	/*
	 * listens for player clicking on the board and prompts based on if user clicked correct square
	 */
	private class clickListener implements MouseListener{
		public void mouseEntered (MouseEvent event){ }
		public void mouseExited (MouseEvent event){}
		public void mousePressed (MouseEvent event){}
		public void mouseReleased (MouseEvent event){}
		public void mouseClicked (MouseEvent event){
			SwingWorker sw1 = new SwingWorker() { 
				// Method 
				@Override
				protected String doInBackground() throws Exception { 
					// Defining what thread will do here 
			
					if(players.get(currTurn).isHuman()){
						
						int cellHeight = (theInstance.getHeight()) / numRows;
						int cellWidth = (theInstance.getWidth()) / numColumns;
						int x = event.getX()/cellWidth;
						int y = event.getY()/cellHeight;
						if(targets.contains(grid[y][x])){
							humanMoved = true;
							players.get(currTurn).setColumn(x);
							players.get(currTurn).setRow(y);
							for (BoardCell cell : targets){
								cell.setinRange(false);
							}
							targets.clear();
							repaint();
							if(grid[y][x].isRoom()){
								SuggestionDialog diag = new SuggestionDialog(false);
								if(!diag.getCanceled()){
									players.get(currTurn).markCardAsSeen(handleSuggertion(nameToCard(diag.getRoom()), nameToCard(diag.getPerson()), nameToCard(diag.getWeapon())));
								}
							}
							GameControlPanel.getInstance().update();
							HandDisplayPanel.getInstance().updatePanel();
						}
						else{
							JOptionPane.showMessageDialog(null, "Click a valid move target or click Next");
						}
					}

				
					return "Finished Execution"; 
				} 
			};
			sw1.execute();
		}
	}

	private void endGame(){
		((JFrame)SwingUtilities.getWindowAncestor(this)).dispose();
	}

	/**
	 * returns true if error message should be displayed
	 */
	public boolean nextClicked(){
		if(players.get(currTurn).isHuman()){
			if(!humanMoved){
				return true;
			}
		}
		else{
			Object[] outcome = ((ComputerPlayer)(players.get(currTurn))).play(targets);
			Solution suggestion = (Solution)(outcome[0]);
			boolean doneFlag = (boolean)(outcome[1]);
			if(doneFlag){
				if (suggestion.equals(theAnswer)){
					// computer won
					JOptionPane.showMessageDialog(null, "The Computer WON!");
					JOptionPane.showMessageDialog(null, "You LOOSE");
					endGame();
				}
				else{
					//computer lost
					lastSolution = suggestion;
					players.get(currTurn).lost();
				}
			}
			else if (suggestion != null){
				Card card = handleSuggertion(suggestion);
				if(card != null){
					players.get(currTurn).markCardAsSeen(card);
				}
			}
		}
		dice = rand.nextInt(6)+1;

		boolean wasHuman = false;
		if(currTurn == 0){
			wasHuman = true;
		}
		do{
			currTurn = (currTurn+1)%players.size();
		} while(players.get(currTurn).getLost());
		if(currTurn == 0 && wasHuman){
			JOptionPane.showMessageDialog(null, "All Computers Lost");
			JOptionPane.showMessageDialog(null, "You WIN!!");
			endGame();
		}

		calcTargets(grid[players.get(currTurn).getRow()][players.get(currTurn).getColumn()], dice);
		if (players.get(currTurn).getCalled()){
			targets.add(grid[players.get(currTurn).getRow()][players.get(currTurn).getColumn()]);
			players.get(currTurn).setCalled(false);
		}
		humanMoved = false;
		return false;
	}
	/**
	 * returns 0 if canceled, 1 if player cant go, 2 if wrong, and 3 if right
	 */
	public short accuseClicked(SuggestionDialog dialog){
		// actions for when player clicks accuse button
		if(humanMoved || !isCurrHuman()){
			return 1;
		}
		if (dialog.getCanceled()){
			return 0;
		}
		if (checkAccusation(nameToCard(dialog.getRoom()),nameToCard(dialog.getPerson()),nameToCard(dialog.getWeapon()))){
			return 3;
		}
		return 2;
	}
	
	/*
	 * Deal the cards to players
	 */
	public void deal() {
		Collections.shuffle(deck);
		// get solution
		boolean needPerson = true;
		boolean needWeapon = true;
		boolean needRoom = true;
		int[] removes = {-1,-1,-1};
		
		for (int ind = 0;ind<deck.size();++ind) {
			if(deck.get(ind).getCardType() == CardType.PERSON && needPerson) {
				theAnswer.setPerson(deck.get(ind));
				needPerson = false;
				removes[0] = ind;
			}
			else if(deck.get(ind).getCardType() == CardType.WEAPON && needWeapon) {
				theAnswer.setWeapon(deck.get(ind));
				needWeapon = false;
				removes[1] = ind;
			}
			else if(deck.get(ind).getCardType() == CardType.ROOM && needRoom) {
				theAnswer.setRoom(deck.get(ind));
				needRoom = false;
				removes[2] = ind;
			}
			else if(!needPerson && !needWeapon && !needRoom) {
				break;
			}
		}
		
		Arrays.sort(removes);
		deck.remove(removes[0]);
		deck.remove(removes[1]-1);
		deck.remove(removes[2]-2);
		
		//deal to players
		int currentPlayer = 0;
		while(!deck.isEmpty()) {
			players.get(currentPlayer).addCard(deck.get(0));
			deck.remove(0);
			++currentPlayer;
			if(currentPlayer >= players.size()) {
				currentPlayer = 0;
			}
		}
	}
	
	public boolean checkAccusation(Card room, Card person, Card weapon) {
		return (theAnswer.getRoom() ==room && theAnswer.getPerson() == person && theAnswer.getWeapon() == weapon);
	}

	public Card handleSuggertion(Solution solution) {
		return handleSuggertion(solution.getRoom(), solution.getPerson(), solution.getWeapon());
	}
	public Card handleSuggertion(Card room, Card person, Card weapon) {
		lastGuess = new Solution(room,person,weapon);
		Card out = null;
		int currPlayer = currTurn+1;

		//update gui

		for(Player player : players){
			if(player.getName().equals(person.getName())){
				player.setColumn(players.get(currTurn).getColumn());
				player.setRow(players.get(currTurn).getRow());
				player.setCalled(true);
				break;
			}
		}
		while(currPlayer != currTurn && out == null) {
			if(currPlayer == players.size()) {
				currPlayer = 0;
			}
			else {
				out = players.get(currPlayer).disproveSuggestion(room, person, weapon);
				disprovedName = players.get(currPlayer).getName();
				++currPlayer;
			}
		}
		if(out == null){
			guessDisproven = false;
		}
		else{
			guessDisproven = true;
			if (currTurn == 0){
				suggestionCard = out.getName();
			}
			else{
				suggestionCard = "Hidden";
			}
			
		}
		return out;
	}

	/**
	 * Calculate the potential paths to cells based on a path len
	 * 
	 * @param startCell
	 * @param pathLength
	 */
	public void calcTargets(BoardCell startCell, int pathLength) {
		targets = new HashSet<>();
		visited = new HashSet<>();
		visited.add(startCell);
		findAllTargets(startCell, pathLength);
	}

	
	/**
	 * Find all of the cells from one start cell to other cells
	 * 
	 * @param startCell
	 * @param pathLength
	 */
	private void findAllTargets(BoardCell startCell, int pathLength){
		
		// check every boardcell in startcell
		for (BoardCell cell : startCell.getAdjList()){

			// if cell is unocupied or is a room, ad it too visited list
			if (!visited.contains(cell) && (!cell.getOccupied() || cell.isRoom())){
				
				visited.add(cell);
				if(pathLength == 1 || cell.isRoom()){
					if(isCurrHuman()){
						cell.setinRange(true);
					}
					targets.add(cell);
				}
				else{

					// Recursive check to for near targets 
					findAllTargets(cell,pathLength-1);
				}

				// clear cell from visited list for recursion 
				visited.remove(cell);
			}

		}
	}

	/**
	 * Create a list of adjacent squares for the entire grid
	 */
	private void calcAdjacencies() {
		for (int row = 0; row < numRows; ++row) {
			for (int col = 0; col < numColumns; ++col) {
				
				// Create new cell
				BoardCell cell = grid[row][col];
				
				// If the cell is a room center, it needs an adjaceny to its secret passage
				if(cell.isRoom()) {
					if(cell.isRoomCenter()) {

						// Get the secret room char from the cell
						char secretPassage = roomMap.get(cell.getInitial()).getSecretPassage();

						// Check if secret room actually exists
						if (secretPassage != '0') {
							BoardCell secretRoom = roomMap.get(secretPassage).getCenterCell();
							cell.addAdjacency(secretRoom);
							secretRoom.addAdjacency(cell);
						}
					}
				}
				// Check if inbounds then if adjacent to all cells that are not rooms
				else {
					if (row > 0){
						doAdjacency(cell,grid[row-1][col],DoorDirection.UP);
					}
					if (row < numRows-1){
						doAdjacency(cell,grid[row+1][col],DoorDirection.DOWN);
					}
					if (col > 0){
						doAdjacency(cell,grid[row][col-1],DoorDirection.LEFT);
					}
					if (col < numColumns-1){
						doAdjacency(cell,grid[row][col+1],DoorDirection.RIGHT);
					}
				}
			}
		}
	}
	
	/**
	 * calculates if a cell should be considered adjacent or not
	 * @param mainCell
	 * @param cell
	 * @param reletive
	 */
	private void doAdjacency(BoardCell mainCell,BoardCell cell,DoorDirection reletive) {
		// If cell is a walkway, it is adjacent
		if(cell.getInitial() == 'W') {
			mainCell.addAdjacency(cell);
		}
		// Check if cell is a door
		else if(cell.isRoom()) {
			DoorDirection direction = mainCell.getDoorDirection();

			//check that the door is the right way
			if(direction != DoorDirection.NONE && direction == reletive) {
				BoardCell centCell = roomMap.get(cell.getInitial()).getCenterCell();
				centCell.addAdjacency(mainCell);
				mainCell.addAdjacency(centCell);
			}
		}
	}
	
	
	/**
	 * Load and parse the setup CSV into respecitive room cells
	 * @throws BadConfigFormatException
	 * @throws FileNotFoundException
	 */
	public void loadSetupConfig() throws BadConfigFormatException, FileNotFoundException{
		// Load the file into memory
		File file = new File("data/"+setupConfigFile);
		
		boolean needHuman = true;
		
		// Try to process the file, throw badConfig if unable
		try (Scanner reader = new Scanner(file)) {
			// While not the last line of the file
			while(reader.hasNextLine()) {

				// Store next line in mem
				String data = reader.nextLine();

				// Check the formating of line
				if(!data.substring(0, 1).equals("/")){
					
					// Logic for determining if line is correct
					if(data.substring(0, 4).equals("Room") || data.substring(0, 5).equals("Space")) {
						// Gets data and makes rooms and roomMap
						String[] splitData = data.split(", ",3);
						Room room = new Room(splitData[1]);
						roomMap.put(splitData[2].charAt(0), room);
						if (splitData[0].equals("Room")) {
							Card card = new Card(splitData[1],CardType.ROOM);
							deck.add(card);
							allCards.add(card);
						}
					}
					else if(data.substring(0, 6).equals("Player")) {
						// Gets players
						String[] splitData = data.split(", ",3);
						if (needHuman) {
							players.add(new HumanPlayer(splitData[1],splitData[2]));
							needHuman = false;
						}
						else {
							players.add(new ComputerPlayer(splitData[1],splitData[2]));
						}
						Card card = new Card(splitData[1],CardType.PERSON);
						deck.add(card);
						allCards.add(card);
					}
					else if(data.substring(0, 6).equals("Weapon")) {
						// Gets weapons
						String[] splitData = data.split(", ",2);
						Card card = new Card(splitData[1],CardType.WEAPON);
						deck.add(card);
						allCards.add(card);
					}
					else {
						throw new BadConfigFormatException("SetupConfig has impropper starting string");
					}
					
				}
			}
		}
	}

	
	/**
	 * Load and parse the Layout of the board, creating an Array list of the file to then turn into the board
	 * @throws FileNotFoundException
	 * @throws BadConfigFormatException
	 */
	public void loadLayoutConfig() throws FileNotFoundException, BadConfigFormatException {
		List<String[]> tempLayout = new ArrayList<>(); //lines of file

		// Open layout config
		try (BufferedReader reader = new BufferedReader(new FileReader("data/"+layoutConfigFile))) {
			String line;
			while ((line = reader.readLine()) != null) {
				String[] tokens = line.split(",");
				tempLayout.add(tokens);
			}
		} catch (IOException e) {
			// IO > file Exception 
			throw new FileNotFoundException("Could not read layout config file: " + layoutConfigFile);
		}

		// Determine how big grid should be
		numRows = tempLayout.size();
		numColumns = tempLayout.get(0).length;

		// Make a new grid
		grid = new BoardCell[numRows][numColumns];

		// Iterate through each board space and check if valid (rows)
		for (int row = 0; row < numRows; ++row) {
			
			// Check for correct number of columns on the board
			if (tempLayout.get(row).length != numColumns) {
				throw new BadConfigFormatException("Number of columns in the layout does not match.");
			}

			// loop through each of the columns on the board (cols)
			for (int col = 0; col < numColumns; ++col) {
				String cellStr = tempLayout.get(row)[col].trim();

				// Check if cell is empty 
				if (cellStr.isEmpty()) {
					throw new BadConfigFormatException("Found an empty cell in the layout at row " + row + ", column " + col);
				}

				// Check if room has a valid label 
				char initial = cellStr.charAt(0);
				if (!roomMap.containsKey(initial)) {
					throw new BadConfigFormatException("Layout contains a room not specified in the setup: " + initial);
				}

				// If no Bad format, init cell into board with repective letter
				grid[row][col] = new BoardCell(row, col, initial);
				
				// check if it is a room
				if (initial != 'W' && initial != 'X') {
					grid[row][col].setRoom(true);
				}
				// Logic to deal with board spaces with 2 chars
				if(cellStr.length() > 1){
					char secondChar = cellStr.charAt(1);
					switch(secondChar) {
					case '>':
						grid[row][col].setDoorway(DoorDirection.RIGHT);
						break;
					case '<':
						grid[row][col].setDoorway(DoorDirection.LEFT);
						break;
					case 'v':
						grid[row][col].setDoorway(DoorDirection.DOWN);
						break;
					case '^':
						grid[row][col].setDoorway(DoorDirection.UP);
						break;
					case '#':
						grid[row][col].setRoomLabel();
						roomMap.get(initial).setLabelCell(grid[row][col]);
						break;
					case '*':
						grid[row][col].setRoomCenter();
						roomMap.get(initial).setCenterCell(grid[row][col]);
						break;
					default:
						grid[row][col].setSecretPassage(secondChar);
						roomMap.get(initial).setSecretPassage(secondChar);
					}
				}
			}
		}
	}

	private Card nameToCard(String name){
		for(Card card : allCards){
			if(card.getName() == name){
				return card;
			}
		}
		return null;
	}

	// Getters and Setters

	public boolean getHumanMoved(){
		return humanMoved;
	}

	public String getHumanRoom(){
		return roomMap.get(grid[players.get(0).getRow()][players.get(0).getColumn()].getInitial()).getName();
	}

	public Solution getLastSolution(){
		return lastSolution;
	}

	public Solution getLastGuess(){
		return lastGuess;
	}

	public boolean getGuessDisproven(){
		return guessDisproven;
	}

	public int getDice(){
		return dice;
	}

	public boolean isCurrHuman(){
		return players.get(currTurn).isHuman();
	}

	public Player getCurrplayer(){
		return players.get(currTurn);
	}

	public String getSuggestionCard(){
		return suggestionCard;
	}

	public String getDisprovedName(){
		return disprovedName;
	}
	/**
	 * Set paths to config file and setup file
	 * @param layoutConfigFile
	 * @param setupConfigFile
	 */
	public void setConfigFiles(String layoutConfigFile, String setupConfigFile) {
		this.layoutConfigFile = layoutConfigFile;
		this.setupConfigFile = setupConfigFile;
	}
	
	public Map<Character, Room> getRoomMap() {
		return roomMap;
	}
	
	// Get a target list of the board
	public Set<BoardCell> getTargets() {
		return targets;
	}

	// Get a cell from the board
	public BoardCell getCell(int row, int col) {
		return grid[row][col];
	}

	// Get the adjacency list of a cell at a location 
	public Set<BoardCell> getAdjList(int row, int col) {
		return grid[row][col].getAdjList();
	}

	// Return a room type based on a char
	public Room getRoom(char c) {
		return roomMap.get(c);
	}

	// Return number of board columns 
	public int getNumColumns() {
		return numColumns;
	}

	// Return number of rows
	public int getNumRows() {
		return numRows;
	}

	// Get the initial char of a room based on  it's cell 
	public Room getRoom(BoardCell cell) {
		return getRoom(cell.getInitial());
	}
	
	public Card getCard(int ind) {
		return deck.get(ind);
	}
	
	public List<Player> getPlayers() {
		return players;
	}
	
	public List<Card> getDeck() {
		return deck;
	}
	
	public Solution getAnswer() {
		return theAnswer;
	}

	public List<Card> getAllCards() {
		return allCards;
	}
	

	public void setAnswer(Card room,Card person,Card weapon) {
		theAnswer.setRoom(room);
		theAnswer.setPerson(person);
		theAnswer.setWeapon(weapon);
	}
	public void setTurn(int turn) {
		currTurn = turn;
	}
}
