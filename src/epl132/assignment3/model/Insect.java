package epl132.assignment3.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Common parent of ants and termites. Both of them walk the same way
 * (one square up, down, left or right), they only differ in what they do
 * with the wood they find, which is left to the subclasses.
 */
public abstract class Insect extends Entity {

    /**
     * The four directions an insect can walk to. It is nested here because
     * nobody outside the insects needs to know about it.
     */
    protected enum Direction {
        /** One row up. */
        UP(0, 1),
        /** One row down. */
        DOWN(0, -1),
        /** One column right. */
        RIGHT(1, 0),
        /** One column left. */
        LEFT(-1, 0);

        /** Change of x when walking this way. */
        private final int dx;
        /** Change of y when walking this way. */
        private final int dy;

        /**
         * Creates a direction.
         *
         * @param dx change of x
         * @param dy change of y
         */
        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
    }

    /**
     * Creates an insect at the given position.
     *
     * @param x starting column
     * @param y starting row
     */
    protected Insect(int x, int y) {
        super(x, y);
    }

    /**
     * Moves the insect one square in a random direction. Only the directions
     * that keep it inside the world are taken into account, so an insect
     * standing on the edge just picks one of the other ways.
     *
     * @param world the world the insect walks in
     */
    protected void move(World world) {
        World.Cell here = world.cellAt(x, y);
        List<World.Cell> options = new ArrayList<>(4);

        for (Direction d : Direction.values()) {
            World.Cell next = here.neighbour(d.dx, d.dy);
            if (next != null) {
                options.add(next);
            }
        }

        // only happens in a 1x1 world, there is nowhere to go
        if (options.isEmpty()) {
            return;
        }
        // randomly move the insect to a valid place in the World world
        world.relocate(this, options.get(RANDOM.nextInt(options.size())));
    }
}
