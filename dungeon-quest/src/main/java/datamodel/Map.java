package datamodel;

/**
 * Game map with room grid.
 *
 * @author [Giuseppe Maglione]
 */
public class Map {

    /**
     * Horizontal size (number of columns).
     */
    private Integer xSize;
    /**
     * Vertical size (number of rows).
     */
    private Integer ySize;
    /**
     * Two-dimensional grid of rooms.
     */
    private Room[][] worldGrid;

    /**
     * Quest associated with the map.
     * This can be used to track quests that are relevant to the map.
     */
    private Quest quest;

    /**
     * Default constructor. Creates a map with no specified size.
     */
    public Map() {
    }

    /**
     * Constructor that initializes the map with specified dimensions. Creates a
     * grid of empty rooms (null).
     *
     * @param xSize horizontal size of the map
     * @param ySize vertical size of the map
     */
    public Map(Integer xSize, Integer ySize) {
        this.xSize = xSize;
        this.ySize = ySize;
        this.worldGrid = new Room[xSize][ySize];
    }

    /**
     * Returns the horizontal size of the map.
     *
     * @return number of columns in the grid
     */
    public Integer getXSize() {
        return xSize;
    }

    /**
     * Sets the horizontal size of the map.
     *
     * @param xSize new horizontal size
     */
    public void setXSize(Integer xSize) {
        this.xSize = xSize;
    }

    /**
     * Returns the vertical size of the map.
     *
     * @return number of rows in the grid
     */
    public Integer getYSize() {
        return ySize;
    }

    /**
     * Sets the vertical size of the map.
     *
     * @param ySize new vertical size
     */
    public void setYSize(Integer ySize) {
        this.ySize = ySize;
    }

    /**
     * Returns the grid of rooms in the map.
     *
     * @return two-dimensional array of rooms
     */
    public Room[][] getWorldGrid() {
        return worldGrid;
    }

    /**
     * Sets the grid of rooms in the map.
     *
     * @param worldGrid new array of rooms
     */
    public void setWorldGrid(Room[][] worldGrid) {
        this.worldGrid = worldGrid;
    }

    /**
     * Returns the quest associated with the map.
     *
     * @return current quest
     */
    public Quest getQuest() {
        return quest;
    }

    /**
     * Sets the quest associated with the map.
     *
     * @param quest new quest to be set
     */
    public void setQuest(Quest quest) {
        this.quest = quest;
    }
}
