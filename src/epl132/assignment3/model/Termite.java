package epl132.assignment3.model;

/**
 * A termite walks around and sometimes eats rotten wood that lies on its
 * square. If it eats, it does not move in that step.
 */
public class Termite extends Insect {

    /** Chance that a termite decides to eat a rotten piece of wood. */
    public static final double EAT_PROBABILITY = 0.07;

    /**
     * Creates a termite.
     *
     * @param x starting column
     * @param y starting row
     */
    public Termite(int x, int y) {
        super(x, y);
    }

    /**
     * One step of the termite: if there is rotten wood here it eats it with
     * probability {@value #EAT_PROBABILITY}, otherwise it moves.
     *
     * @param world the world the termite lives in
     */
    @Override
    public void act(World world) {
        Wood rotten = world.cellAt(x, y).findWood(true);

        if (rotten != null && RANDOM.nextDouble() < EAT_PROBABILITY) {
            world.removeWood(rotten);
        } else {
            move(world);
        }
    }
}
