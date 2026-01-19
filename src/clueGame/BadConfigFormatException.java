//Authors: Logan Caffey, Kailash Nelson
package clueGame;

import java.util.logging.*;

public class BadConfigFormatException extends Exception {
	private static final long serialVersionUID = 1L;
	// Create new file logger and handler to ouput errors
	private static final Logger logger = Logger.getLogger(BadConfigFormatException.class.getName());

	// Main try catch for logging errors to output file
	static {
		try {
			FileHandler fh = new FileHandler("BadConfigLog.log", true); //append to the existing log file
			logger.addHandler(fh);
			SimpleFormatter formatter = new SimpleFormatter();
			fh.setFormatter(formatter);
		} catch (java.io.IOException e) {
			logger.log(Level.SEVERE, "File logger not working.", e);
		}
	}

	// Default error if config is not correct
	public BadConfigFormatException() {
		super("Configuration file is not formatted correctly.");
		logger.warning(this.getMessage());
	}

	// Error for passed message
	public BadConfigFormatException(String message) {
		super(message);
		logger.warning(message);
	}
}