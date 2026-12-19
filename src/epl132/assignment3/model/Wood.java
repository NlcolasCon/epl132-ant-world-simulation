package epl132.assignment3.model;

/**
 * A piece of wood. It starts good and in every step it may rot. Wood
 * never moves on its own, it only changes place when an ant carries it.
 */
public class Wood extends Entity {

    /** Chance that a good piece of wood rots in one step. */
    public static final double ROT_PROBABILITY = 0.1;

    /** True once the wood has rotted, it never gets good again. */
    private boolean rotten;
    /** True while an ant is holding it (then it is not on any square). */
    private boolean carried;

    /**
     * Creates a good piece of wood.
     *
     * @param x column
     * @param y row
     */
    public Wood(int x, int y) {
        super(x, y);
    }

    /**
     * Tells whether the wood has rotted.
     *
     * @return true if rotten
     */
    public boolean isRotten() {
        return rotten;
    }

    /**
     * Tells whether an ant is carrying this wood right now.
     *
     * @return true if carried
     */
    public boolean isCarried() {
        return carried;
    }

    /**
     * Marks the wood as carried or lying on the ground. Only the world
     * calls this, when an ant picks it up or drops it.
     *
     * @param carried the new state
     */
    void setCarried(boolean carried) {
        this.carried = carried;
    }

    /**
     * One step of the wood: if it is still good it rots with probability
     * {@value #ROT_PROBABILITY}. This also happens while it is carried.
     *
     * @param world the world (not needed by wood, kept for the common interface)
     */
    @Override
    public void act(World world) {
        if (!rotten && RANDOM.nextDouble() < ROT_PROBABILITY) {
            rotten = true;
        }
    }
}
