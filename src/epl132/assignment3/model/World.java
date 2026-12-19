package epl132.assignment3.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The two dimensional world of size maxX * maxY. It keeps every ant,
 * termite and piece of wood, and a grid of {@link Cell}s so that we can
 * quickly find what is on a given square without searching every list.
 */
public class World {

    /** Number of columns, valid x values are 0 .. maxX-1. */
    private final int maxX;
    /** Number of rows, valid y values are 0 .. maxY-1. */
    private final int maxY;
    /** The squares of the world, indexed as grid[x][y]. */
    private final Cell[][] grid;

    /** All the ants, in the order they act. */
    private final List<Ant> ants = new ArrayList<>();
    /** All the termites, in the order they act. */
    private final List<Termite> termites = new ArrayList<>();
    /** All the wood that still exists (lying around or carried). */
    private final List<Wood> woods = new ArrayList<>();
    /** How many pieces of wood the termites have eaten so far. */
    private int woodEaten;

    /**
     * Square of the world. It is an inner (non static) class on purpose:
     * every cell belongs to one world and uses that world's grid to find its
     * neighbours, so it needs a reference to the outer object.
     */
    public class Cell {

        /** Column of this square. */
        private final int x;
        /** Row of this square. */
        private final int y;
        /** Ants, termites and loose (not carried) wood standing here. */
        private final List<Entity> contents = new ArrayList<>();

        /**
         * Creates an empty square.
         *
         * @param x column
         * @param y row
         */
        private Cell(int x, int y) {
            this.x = x;
            this.y = y;
        }

        /**
         * Returns the square next to this one, or null if that would be
         * outside of the world.
         *
         * @param dx horizontal step (-1, 0 or 1)
         * @param dy vertical step (-1, 0 or 1)
         * @return the neighbouring cell or null
         */
        Cell neighbour(int dx, int dy) {
            int nx = x + dx;
            int ny = y + dy;
            return isInside(nx, ny) ? grid[nx][ny] : null;
        }

        /**
         * Finds a loose piece of wood on this square.
         *
         * @param rotten true to look for rotten wood, false for good wood
         * @return such a piece of wood, or null if there is none
         */
        Wood findWood(boolean rotten) {
            for (Entity e : contents) {
                if (e instanceof Wood w && w.isRotten() == rotten) {
                    return w;
                }
            }
            return null;
        }

        /**
         * Tells whether any loose wood (good or rotten) lies here.
         *
         * @return true if there is wood on this square
         */
        boolean hasWood() {
            return countWood(false) + countWood(true) > 0;
        }

        /**
         * Counts the ants on this square, carrying or not.
         *
         * @return number of ants
         */
        public int countAnts() {
            int n = 0;
            for (Entity e : contents) {
                if (e instanceof Ant) {
                    n++;
                }
            }
            return n;
        }

        /**
         * Counts the ants on this square that carry wood.
         *
         * @return number of carrying ants
         */
        public int countCarryingAnts() {
            int n = 0;
            for (Entity e : contents) {
                if (e instanceof Ant a && a.isCarrying()) {
                    n++;
                }
            }
            return n;
        }

        /**
         * Counts the termites on this square.
         *
         * @return number of termites
         */
        public int countTermites() {
            int n = 0;
            for (Entity e : contents) {
                if (e instanceof Termite) {
                    n++;
                }
            }
            return n;
        }

        /**
         * Counts the loose wood lying on this square.
         *
         * @param rotten true to count rotten wood, false to count good wood
         * @return number of pieces
         */
        public int countWood(boolean rotten) {
            int n = 0;
            for (Entity e : contents) {
                if (e instanceof Wood w && w.isRotten() == rotten) {
                    n++;
                }
            }
            return n;
        }

        /**
         * Tells whether nothing at all is on this square.
         *
         * @return true if empty
         */
        public boolean isEmpty() {
            return contents.isEmpty();
        }
    }

    /**
     * Builds a world and scatters the ants, termites and wood randomly.
     *
     * @param maxX number of columns (at least 1)
     * @param maxY number of rows (at least 1)
     * @param antCount number of ants
     * @param termiteCount number of termites
     * @param woodCount number of pieces of wood
     * @throws IllegalArgumentException if a size is not positive or a count is negative
     */
    public World(int maxX, int maxY, int antCount, int termiteCount, int woodCount) {
        if (maxX < 1 || maxY < 1) {
            throw new IllegalArgumentException("The world must be at least 1x1.");
        }
        if (antCount < 0 || termiteCount < 0 || woodCount < 0) {
            throw new IllegalArgumentException("Counts cannot be negative.");
        }
        this.maxX = maxX;
        this.maxY = maxY;

        grid = new Cell[maxX][maxY];
        for (int i = 0; i < maxX; i++) {
            for (int j = 0; j < maxY; j++) {
                grid[i][j] = new Cell(i, j);
            }
        }

        for (int i = 0; i < antCount; i++) {
            add(ants, new Ant(randomX(), randomY()));
        }
        for (int i = 0; i < termiteCount; i++) {
            add(termites, new Termite(randomX(), randomY()));
        }
        for (int i = 0; i < woodCount; i++) {
            add(woods, new Wood(randomX(), randomY()));
        }
    }

    /**
     * Puts a new entity in its list and on its square.
     *
     * @param <T> kind of entity
     * @param list the list it belongs to
     * @param e the entity
     */
    private <T extends Entity> void add(List<T> list, T e) {
        list.add(e);
        grid[e.x][e.y].contents.add(e);
    }

    /**
     * Random column inside the world.
     *
     * @return x value in [0, maxX)
     */
    private int randomX() {
        return Entity.RANDOM.nextInt(maxX);
    }

    /**
     * Random row inside the world.
     *
     * @return y value in [0, maxY)
     */
    private int randomY() {
        return Entity.RANDOM.nextInt(maxY);
    }

    /**
     * Tells whether a position is inside the world.
     *
     * @param x column
     * @param y row
     * @return true if 0 &lt;= x &lt; maxX and 0 &lt;= y &lt; maxY
     */
    public boolean isInside(int x, int y) {
        return x >= 0 && x < maxX && y >= 0 && y < maxY;
    }

    /**
     * Returns the square at a position.
     *
     * @param x column
     * @param y row
     * @return the cell
     * @throws IndexOutOfBoundsException if the position is outside of the world
     */
    public Cell cellAt(int x, int y) {
        if (!isInside(x, y)) {
            throw new IndexOutOfBoundsException("(" + x + "," + y + ") is outside of the world");
        }
        return grid[x][y];
    }

    /**
     * Moves an insect to another square.
     *
     * @param insect the insect that moves
     * @param target the square it goes to
     */
    void relocate(Insect insect, Cell target) {
        grid[insect.x][insect.y].contents.remove(insect);
        target.contents.add(insect);
        insect.x = target.x;
        insect.y = target.y;
    }

    /**
     * Takes a piece of wood off its square because an ant picked it up.
     *
     * @param wood the wood
     */
    void liftWood(Wood wood) {
        grid[wood.x][wood.y].contents.remove(wood);
        wood.setCarried(true);
    }

    /**
     * Puts a carried piece of wood down on a square.
     *
     * @param wood the wood
     * @param x column where it is dropped
     * @param y row where it is dropped
     */
    void placeWood(Wood wood, int x, int y) {
        wood.x = x;
        wood.y = y;
        wood.setCarried(false);
        grid[x][y].contents.add(wood);
    }

    /**
     * Destroys a piece of wood (a termite ate it).
     *
     * @param wood the wood
     */
    void removeWood(Wood wood) {
        grid[wood.x][wood.y].contents.remove(wood);
        woods.remove(wood);
        woodEaten++;
    }

    /**
     * Checks if all the wood lies on the same square and no ant is holding any.
     *
     * @return true if the wood has been gathered in one place
     */
    public boolean isWoodGathered() {
        if (woods.isEmpty()) {
            return false;
        }
        Wood first = woods.get(0);
        for (Wood w : woods) {
            if (w.isCarried() || w.x != first.x || w.y != first.y) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if there is no wood left in the world.
     *
     * @return true if every piece was eaten
     */
    public boolean hasNoWood() {
        return woods.isEmpty();
    }

    /**
     * Counts the pieces of wood that are rotten (carried or not).
     *
     * @return number of rotten pieces
     */
    public int countRottenWood() {
        int n = 0;
        for (Wood w : woods) {
            if (w.isRotten()) {
                n++;
            }
        }
        return n;
    }

    /**
     * Counts the ants that are carrying wood right now.
     *
     * @return number of carrying ants
     */
    public int countCarryingAnts() {
        int n = 0;
        for (Ant a : ants) {
            if (a.isCarrying()) {
                n++;
            }
        }
        return n;
    }

    /**
     * Returns the number of columns.
     *
     * @return maxX
     */
    public int getMaxX() {
        return maxX;
    }

    /**
     * Returns the number of rows.
     *
     * @return maxY
     */
    public int getMaxY() {
        return maxY;
    }

    /**
     * Returns the ants (read only).
     *
     * @return list of ants
     */
    public List<Ant> getAnts() {
        return Collections.unmodifiableList(ants);
    }

    /**
     * Returns the termites (read only).
     *
     * @return list of termites
     */
    public List<Termite> getTermites() {
        return Collections.unmodifiableList(termites);
    }

    /**
     * Returns the wood that still exists (read only).
     *
     * @return list of wood
     */
    public List<Wood> getWoods() {
        return Collections.unmodifiableList(woods);
    }

    /**
     * Returns how many pieces of wood were eaten by termites.
     *
     * @return eaten wood
     */
    public int getWoodEaten() {
        return woodEaten;
    }
}
