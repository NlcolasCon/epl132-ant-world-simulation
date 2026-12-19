package epl132.assignment3.view;

import epl132.assignment3.model.World;

/**
 * Base class of every way of presenting the world to the user.
 * <p>
 * The way the world is walked is the same for every view, so it is written
 * once here in {@link #show(World, int)}: first the largest amounts are
 * found, then every position is visited from the top row to the bottom and
 * from left to right. What actually happens at each part (printing a line,
 * painting a square, ...) is left to the subclasses through the abstract
 * methods.
 */
public abstract class WorldView {

    /**
     * What lies on one position of the world, counted once so that the
     * subclasses only have to present it.
     */
    protected static class Contents {

        /** All the ants, carrying or not. */
        protected int ants;
        /** Ants that carry wood (they are also counted in {@link #ants}). */
        protected int carryingAnts;
        /** Termites. */
        protected int termites;
        /** Good wood lying on the position. */
        protected int wood;
        /** Rotten wood lying on the position. */
        protected int rottenWood;

        /**
         * Creates contents with every amount zero.
         */
        protected Contents() {
        }

        /**
         * Counts what is on a position of the world.
         *
         * @param cell the position
         */
        protected Contents(World.Cell cell) {
            ants = cell.countAnts();
            carryingAnts = cell.countCarryingAnts();
            termites = cell.countTermites();
            wood = cell.countWood(false);
            rottenWood = cell.countWood(true);
        }

        /**
         * Keeps, for every kind, the largest of this and the other amount.
         *
         * @param other contents of another position
         */
        protected void keepLargest(Contents other) {
            ants = Math.max(ants, other.ants);
            carryingAnts = Math.max(carryingAnts, other.carryingAnts);
            termites = Math.max(termites, other.termites);
            wood = Math.max(wood, other.wood);
            rottenWood = Math.max(rottenWood, other.rottenWood);
        }

        /**
         * Tells whether there is nothing on the position.
         *
         * @return true if every amount is zero
         */
        protected boolean isEmpty() {
            return ants + termites + wood + rottenWood == 0;
        }
    }

    /**
     * Constructor for the subclasses.
     */
    protected WorldView() {
    }

    /**
     * Shows the world: what is on every position and how much of it.
     * This is the same for every view, so subclasses cannot change it,
     * they fill in the steps instead.
     *
     * @param world the world to show
     * @param steps how many steps have been simulated
     */
    public final void show(World world, int steps) {
        // the subclasses need the largest amounts (column width, colour scale)
        Contents most = new Contents();
        for (int x = 0; x < world.getMaxX(); x++) {
            for (int y = 0; y < world.getMaxY(); y++) {
                most.keepLargest(new Contents(world.cellAt(x, y)));
            }
        }

        begin(world, steps, most);
        for (int y = world.getMaxY() - 1; y >= 0; y--) {
            beginRow(y);
            for (int x = 0; x < world.getMaxX(); x++) {
                showPosition(x, y, new Contents(world.cellAt(x, y)));
            }
            endRow(y);
        }
        end(world, steps);
    }

    /**
     * Called once before any position is shown.
     *
     * @param world the world
     * @param steps how many steps have been simulated
     * @param most the largest amount of every kind found on one position
     */
    protected abstract void begin(World world, int steps, Contents most);

    /**
     * Called before the positions of a row. Does nothing by default.
     *
     * @param y the row
     */
    protected void beginRow(int y) {
    }

    /**
     * Shows one position of the world.
     *
     * @param x column
     * @param y row
     * @param contents what is on the position
     */
    protected abstract void showPosition(int x, int y, Contents contents);

    /**
     * Called after the positions of a row. Does nothing by default.
     *
     * @param y the row
     */
    protected void endRow(int y) {
    }

    /**
     * Called once after every position has been shown.
     *
     * @param world the world
     * @param steps how many steps have been simulated
     */
    protected abstract void end(World world, int steps);

    /**
     * Builds the line with the totals of the world, shared by all views.
     *
     * @param world the world
     * @param steps how many steps have been simulated
     * @return the totals as text
     */
    protected String totals(World world, int steps) {
        return "Step " + steps
                + " | ants " + world.getAnts().size() + " (" + world.countCarryingAnts() + " carrying)"
                + " | termites " + world.getTermites().size()
                + " | wood " + world.getWoods().size() + " (" + world.countRottenWood() + " rotten)"
                + " | eaten " + world.getWoodEaten();
    }
}
