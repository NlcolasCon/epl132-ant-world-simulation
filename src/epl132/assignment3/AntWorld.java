package epl132.assignment3;

import java.util.Scanner;

import epl132.assignment3.model.World;
import epl132.assignment3.simulation.Simulation;
import epl132.assignment3.view.ConsoleView;
import epl132.assignment3.view.GraphicView;
import epl132.assignment3.view.WorldView;

/**
 * Entry point of the ant world simulation. It asks the user for the
 * settings, runs the simulation and lets the user see the result in the
 * console, in a StdDraw window, or both.
 */
public class AntWorld {

    /** Message returned by the simulation when it stopped because of maxSteps. */
    private static final String STEP_LIMIT = "the step limit was reached";

    /** Reads everything the user types. */
    private final Scanner scanner = new Scanner(System.in);
    /** True once a StdDraw window has been opened. */
    private boolean graphicsShown;

    /**
     * Creates the program, ready to read from the keyboard.
     */
    public AntWorld() {
    }

    /**
     * Starts the program.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        AntWorld app = new AntWorld();
        app.start();
        app.waitForGraphics();
        System.exit(0); // also closes any StdDraw window that is still open
    }

    /**
     * If a graphics window is open, waits for Enter before the program ends,
     * otherwise the window would disappear before the user could look at it.
     */
    private void waitForGraphics() {
        if (graphicsShown) {
            System.out.println("Press Enter to close the graphics window and exit.");
            scanner.nextLine(); // rest of the line of the last number typed
            scanner.nextLine();
        }
    }

    /**
     * Reads the settings, runs the simulation and handles the menus.
     */
    private void start() {
        System.out.println("===== Ant world simulation =====");
        int ants = readInt("Number of ants: ", 0, Integer.MAX_VALUE);
        int termites = readInt("Number of termites: ", 0, Integer.MAX_VALUE);
        int maxX = readInt("World width (maxX): ", 1, Integer.MAX_VALUE);
        int maxY = readInt("World height (maxY): ", 1, Integer.MAX_VALUE);
        int wood = readInt("Pieces of wood: ", 0, Integer.MAX_VALUE);
        int maxSteps = readInt("Number of steps (maxSteps): ", 1, Integer.MAX_VALUE);

        Simulation simulation = new Simulation(new World(maxX, maxY, ants, termites, wood), maxSteps);
        String outcome = simulation.run();
        report(simulation, outcome);

        // the user may keep adding steps for as long as the limit is what stopped us
        while (outcome.equals(STEP_LIMIT)) {
            System.out.println("What do you want to do?");
            System.out.println("  1) Continue the simulation for more steps");
            System.out.println("  2) Show the result");
            System.out.println("  3) Exit");
            int choice = readInt("> ", 1, 3);

            if (choice == 3) {
                System.out.println("Bye!");
                return;
            }
            if (choice == 2) {
                showResult(simulation);
                continue;
            }
            simulation.addSteps(readInt("How many more steps? ", 1, Integer.MAX_VALUE));
            outcome = simulation.run();
            report(simulation, outcome);
        }

        System.out.println("Show the result?");
        System.out.println("  1) Yes");
        System.out.println("  2) No");
        if (readInt("> ", 1, 2) == 1) {
            showResult(simulation);
        }
        System.out.println("Bye!");
    }

    /**
     * Asks for a whole number with the Scanner until it is between min and max.
     *
     * @param prompt question shown to the user
     * @param min smallest accepted value
     * @param max largest accepted value
     * @return the number the user gave
     */
    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextInt()) {
                System.out.println("That is not a whole number, try again.");
                scanner.next(); // throw away the wrong input
                continue;
            }
            int value = scanner.nextInt();
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please give a number between " + min + " and " + max + ".");
        }
    }

    /**
     * Tells the user why and when the simulation stopped.
     *
     * @param simulation the simulation
     * @param outcome the reason it stopped
     */
    private void report(Simulation simulation, String outcome) {
        System.out.println();
        System.out.println("Simulation stopped after " + simulation.getCurrentSteps()
                + " steps: " + outcome + ".");
    }

    /**
     * Asks the user how to present the world and shows it.
     *
     * @param simulation the simulation whose world is shown
     */
    private void showResult(Simulation simulation) {
        System.out.println("How should the result be shown?");
        System.out.println("  1) Console");
        System.out.println("  2) Graphics (StdDraw)");
        System.out.println("  3) Both");
        int choice = readInt("> ", 1, 3);

        // polymorphism: show() runs the same way, each view fills in its own steps
        WorldView[] views;
        if (choice == 1) {
            views = new WorldView[] { new ConsoleView() };
        } else if (choice == 2) {
            views = new WorldView[] { new GraphicView() };
        } else {
            views = new WorldView[] { new ConsoleView(), new GraphicView() };
        }
        for (WorldView view : views) {
            view.show(simulation.getWorld(), simulation.getCurrentSteps());
        }
        if (choice != 1) {
            graphicsShown = true;
        }
    }
}
