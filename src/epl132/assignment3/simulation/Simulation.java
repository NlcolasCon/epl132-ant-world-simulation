package epl132.assignment3.simulation;

import java.util.List;

import epl132.assignment3.model.Entity;
import epl132.assignment3.model.World;

/**
 * Runs the world step by step until one of the ending conditions holds.
 * In each step the ants act first, then the termites and the wood last.
 */
public class Simulation {

    /** The world being simulated. */
    private final World world;
    /** Steps done so far. */
    private int currentSteps;
    /** Step limit, it grows when the user asks for more steps. */
    private int maxSteps;

    /**
     * Creates a simulation for a world.
     *
     * @param world the world to simulate
     * @param maxSteps how many steps to run at most (at least 1)
     */
    public Simulation(World world, int maxSteps) {
        if (maxSteps < 1) {
            throw new IllegalArgumentException("maxSteps must be positive.");
        }
        this.world = world;
        this.maxSteps = maxSteps;
    }

    /**
     * Runs steps until the wood is gathered, there is no wood left or the
     * step limit is reached. It also stops straight away when there are no
     * ants and no termites, since then the wood can never move or be eaten.
     * It can be called again after {@link #addSteps(int)} to continue from
     * where it stopped.
     *
     * @return the reason it stopped
     */
    public String run() {
        while (true) {
            if (world.isWoodGathered()) {
                return "all the wood was gathered in one place";
            }
            if (world.hasNoWood()) {
                return "there is no wood left";
            }
            if (world.getAnts().isEmpty() && world.getTermites().isEmpty()) {
                return "there are no ants or termites";
            }
            if (currentSteps >= maxSteps) {
                return "the step limit was reached";
            }
            step();
        }
    }

    /**
     * Does one step of the whole world.
     */
    private void step() {
        actAll(world.getAnts());
        actAll(world.getTermites());
        actAll(world.getWoods()); // wood always goes last
        currentSteps++;
    }

    /**
     * Lets every entity of a group do its action. Thanks to polymorphism the
     * same loop works for ants, termites and wood.
     *
     * @param group the entities that act
     */
    private void actAll(List<? extends Entity> group) {
        for (Entity e : group) {
            e.act(world);
        }
    }

    /**
     * Allows the simulation to run for some more steps.
     *
     * @param extra additional steps (at least 1)
     */
    public void addSteps(int extra) {
        if (extra < 1) {
            throw new IllegalArgumentException("Extra steps must be positive.");
        }
        maxSteps += extra;
    }

    /**
     * Returns the steps done so far.
     *
     * @return currentSteps
     */
    public int getCurrentSteps() {
        return currentSteps;
    }

    /**
     * Returns the current step limit.
     *
     * @return maxSteps
     */
    public int getMaxSteps() {
        return maxSteps;
    }

    /**
     * Returns the simulated world.
     *
     * @return the world
     */
    public World getWorld() {
        return world;
    }
}
