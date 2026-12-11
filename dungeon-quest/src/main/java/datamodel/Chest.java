package datamodel;

/**
 * Chest containing items.
 *
 * @author [Giuseppe Maglione]
 */
public class Chest {

    /**
     * Indicates whether the chest is locked (true) or unlocked (false).
     */
    private boolean locked;
    /**
     * Inventory representing the contents of the chest.
     */
    private Inventory content;

    /**
     * Default constructor.
     */
    public Chest() {
        this.locked = false;
        this.content = new Inventory();
    }

    /**
     * Constructor that allows specifying if the chest is locked.
     *
     * @param isLocked true if the chest should be initially locked, false
     *                 otherwise
     */
    public Chest(final boolean isLocked) {
        this.locked = isLocked;
        this.content = new Inventory();
    }

    /**
     * Checks if the chest is locked.
     *
     * @return true if the chest is locked, false if it is unlocked
     */
    public boolean isLocked() {
        return locked;
    }

    /**
     * Sets the locked state of the chest.
     *
     * @param isLocked true to lock the chest, false to unlock it
     */
    public void setLocked(final boolean isLocked) {
        this.locked = isLocked;
    }

    /**
     * Returns the inventory contained in the chest.
     *
     * @return Inventory object with the chest's contents
     */
    public Inventory getContent() {
        return content;
    }

    /**
     * Sets the contents of the chest with a new inventory.
     *
     * @param newContent new Inventory object to assign to the chest
     */
    public void setContent(final Inventory newContent) {
        this.content = newContent;
    }
}
