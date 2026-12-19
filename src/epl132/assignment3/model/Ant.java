package epl132.assignment3.model;

/**
 * An ant walks around and carries good (not rotten) wood from one place to
 * another, trying to put it on top of other wood. In every step it does
 * only one of: move, pick up a piece of wood, or drop the wood it carries.
 */
public class Ant extends Insect {

    /** The wood the ant is holding, or null when its hands are empty. */
    private Wood carried;
    /** Column where the carried wood was picked up. */
    private int pickX;
    /** Row where the carried wood was picked up. */
    private int pickY;
    /**
     * True right after the ant dropped some wood. Without it the ant would
     * pick the same piece straight back up in the next step and never leave.
     */
    private boolean justDropped;

    /**
     * Creates an ant with empty hands.
     *
     * @param x starting column
     * @param y starting row
     */
    public Ant(int x, int y) {
        super(x, y);
    }

    /**
     * Tells whether the ant is carrying a piece of wood.
     *
     * @return true if it holds wood
     */
    public boolean isCarrying() {
        return carried != null;
    }

    /**
     * One step of the ant. With empty hands it takes good wood if there is
     * any on its square, otherwise it moves. While carrying, it drops the
     * wood if it got rotten, or if it is away from where it found it and
     * there is other wood here. In any other case it keeps walking.
     *
     * @param world the world the ant lives in
     */
    @Override
    public void act(World world) {
        World.Cell here = world.cellAt(x, y);

        if (carried == null) {
            Wood wood = here.findWood(false);
            if (wood != null && !justDropped) {
                pickUp(world, wood);
            } else {
                justDropped = false;
                move(world);
            }
            return;
        }

        // the wood rotted in our hands, leave it right here
        if (carried.isRotten()) {
            drop(world);
            return;
        }

        boolean leftPickupSpot = ((x != pickX) || (y != pickY));
        if (leftPickupSpot && here.hasWood()) {
            drop(world);
            justDropped = true;
        } else {
            move(world);
        }
    }

    /**
     * Takes a piece of wood from the current square.
     *
     * @param world the world
     * @param wood the wood to take
     */
    private void pickUp(World world, Wood wood) {
        world.liftWood(wood);
        carried = wood;
        pickX = x;
        pickY = y;
    }

    /**
     * Leaves the carried wood on the current square.
     *
     * @param world the world
     */
    private void drop(World world) {
        world.placeWood(carried, x, y);
        carried = null;
    }
}
