package net.riezebos.bruus.tbd.visualsandaudio.data;

import java.awt.*;

public class DataClass {
	// A singleton class that holds information that is relevant for multiple
	// classes spread throughout the program
	private static DataClass instance = new DataClass();


	//Original dimensions: 1440, 875
	//The game is designed for this size, the window of the dev laptop. Everything is scaled by the same factor to fit
	//the real window. Where the shape of the screen differs, the game size grows in that direction (a wider screen
	//gets a wider playfield) instead of showing black bars
	private static final int baseWindowWidth = 1728;
	private static final int baseWindowHeight = 1077;
	private int windowWidth = baseWindowWidth;
	private int windowHeight = baseWindowHeight;
	//The size of the real window, as Java reports it (after the scaling the OS applies)
	private int screenWidth = baseWindowWidth;
	private int screenHeight = baseWindowHeight;
	private String textFont = "Lucida Grande";
    public static float maxResolutionFactor = 1.778f;

    public static final int MENU_REPEAT_FIRST_DELAY = 300; // ms a menu direction is held before it repeats
    public static final int MENU_REPEAT_INTERVAL = 100; // ms between repeats after that

	private DataClass() {
		//A first guess, so anything that reads the game size before the window is shown already gets the right size.
		//The window is maximized, so it gets this size; BoardManager sets the real size once the window is visible
		try {
			Rectangle bounds = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
			setScreenSize(bounds.width, bounds.height);
		} catch (Exception e) {
			//No screen available, keep the base size
		}
	}

	public float getResolutionFactor(){
		//Based on the base size, so sprites keep the same size when the playfield grows
		return (float) baseWindowWidth / 1440;
	}


	public static DataClass getInstance() {
		return instance;
	}
	
	public int getWindowWidth() {
		return this.windowWidth;
	}

	public int getWindowHeight() {
		return this.windowHeight;
	}

	public int getPlayableWindowMinHeight(){
		return 0;
	}

	public int getPlayableWindowMaxHeight(){
		return windowHeight;
	}

	public int getInformationCardHeight () {
		return Math.round(60 * getResolutionFactor());
	}

	public int getBoardBlockWidth() {
		return this.windowWidth / getBoardBlockAmount();
	}

	public int getBoardBlockAmount(){
		return 8;
	}

	public void setScreenSize(int screenWidth, int screenHeight) {
		if (screenWidth <= 0 || screenHeight <= 0) {
			return; //The window isn't shown yet, keep the last known size
		}
		this.screenWidth = screenWidth;
		this.screenHeight = screenHeight;
		//The base size fits inside the window at this scale; the side with room to spare grows so the game fills the window
		float scale = getScreenScale();
		this.windowWidth = Math.max(baseWindowWidth, Math.round(screenWidth / scale));
		this.windowHeight = Math.max(baseWindowHeight, Math.round(screenHeight / scale));
	}

	public int getScreenWidth() {
		return screenWidth;
	}

	public int getScreenHeight() {
		return screenHeight;
	}

	//How much the game is scaled to fit the real window, keeping its proportions
	public float getScreenScale() {
		return Math.min((float) screenWidth / baseWindowWidth, (float) screenHeight / baseWindowHeight);
	}

	//Makes g2d draw in game coordinates, scaled to the real window.
	//Call it at the start of a board's paintComponent, on the Graphics2D used for drawing
	public void applyScreenScaling(Graphics2D g2d) {
		float scale = getScreenScale();
		g2d.scale(scale, scale);
	}

	public String getTextFont () {
		return textFont;
	}
}