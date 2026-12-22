package net.riezebos.bruus.tbd.visualsandaudio.data;

import java.awt.*;

public class DataClass {
	// A singleton class that holds information that is relevant for multiple
	// classes spread throughout the program
	private static DataClass instance = new DataClass();


	//Original dimensions: 1440, 875
	//The game always runs at this size, the window of the dev laptop, so every screen gets the same playfield.
	//What is drawn is scaled to the real window, with black bars where the shape of the screen differs
	private final int windowWidth = 1728;
	private final int windowHeight = 1077;
	//The size of the real window, as Java reports it (after the scaling the OS applies)
	private int screenWidth = windowWidth;
	private int screenHeight = windowHeight;
	private String textFont = "Lucida Grande";
    public static float maxResolutionFactor = 1.778f;

    public static final int MENU_REPEAT_FIRST_DELAY = 300; // ms a menu direction is held before it repeats
    public static final int MENU_REPEAT_INTERVAL = 100; // ms between repeats after that

	private DataClass() {
	}

	public float getResolutionFactor(){
		return (float) windowWidth / 1440;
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
	}

	public int getScreenWidth() {
		return screenWidth;
	}

	public int getScreenHeight() {
		return screenHeight;
	}

	//How much the game is scaled to fit the real window, keeping its proportions
	public float getScreenScale() {
		return Math.min((float) screenWidth / windowWidth, (float) screenHeight / windowHeight);
	}

	//Paints the bars beside the game black and makes g2d draw in game coordinates, scaled to the real window.
	//Call it at the start of a board's paintComponent, on the Graphics2D used for drawing
	public void applyScreenScaling(Graphics2D g2d) {
		float scale = getScreenScale();
		int scaledWidth = Math.round(windowWidth * scale);
		int scaledHeight = Math.round(windowHeight * scale);
		int offsetX = (screenWidth - scaledWidth) / 2;
		int offsetY = (screenHeight - scaledHeight) / 2;

		Color oldColor = g2d.getColor();
		g2d.setColor(Color.BLACK);
		g2d.fillRect(0, 0, offsetX, screenHeight); //left
		g2d.fillRect(offsetX + scaledWidth, 0, screenWidth - offsetX - scaledWidth, screenHeight); //right
		g2d.fillRect(0, 0, screenWidth, offsetY); //top
		g2d.fillRect(0, offsetY + scaledHeight, screenWidth, screenHeight - offsetY - scaledHeight); //bottom
		g2d.setColor(oldColor);

		g2d.translate(offsetX, offsetY);
		g2d.scale(scale, scale);
		//Objects outside the playfield (enemies flying in) must not show up in the bars
		g2d.clipRect(0, 0, windowWidth, windowHeight);
	}

	public String getTextFont () {
		return textFont;
	}
}