package epl132.assignment3.model;

import java.util.Random;

/**
 * Anything that lives inside the world and takes part in a simulation step.
 * Ants, termites and pieces of wood all extend this class, so the simulation
 * only has to call {@link #act(World)} on each of them and every one of them
 * does its own thing (polymorphism).
 */
public abstract class Entity {

    /** One random generator shared by the whole simulation. */
    protected static final Random RANDOM = new Random();

    /** Column of the entity, always 0 &lt;= x &lt; maxX. */
    protected int x;
    /** Row of the entity, always 0 &lt;= y &lt; maxY. */
    protected int y;

    /**
     * Creates an entity at the given position.
     *
     * @param x starting column
     * @param y starting row
     */
    protected Entity(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Returns the column of the entity.
     *
     * @return x coordinate
     */
    public int getX() {
        return x;
    }

    /**
     * Returns the row of the entity.
     *
     * @return y coordinate
     */
    public int getY() {
        return y;
    }

    /**
     * Does exactly one action for the current step of the simulation.
     *
     * @param world the world the entity lives in
     */
    public abstract void act(World world);
}
