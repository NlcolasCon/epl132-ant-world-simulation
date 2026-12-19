package epl132.assignment3.view;

import epl132.assignment3.model.World;

/**
 * Prints the world as a table in the console. Every position shows letters
 * with the amount next to them, for example "A2T1W3" means two ants, one
 * termite and three pieces of good wood. Row 0 is printed at the bottom so
 * the picture looks the same as in the graphics window.
 */
public class ConsoleView extends WorldView {

    /** Width of one column of the table, in characters. */
    private int width;
    /** Width of the row numbers on the left. */
    private int labelWidth;
    /** Line printed between the rows. */
    private String separator;
    /** Number of columns of the world being printed. */
    private int maxX;
    /** The row being built, printed in one go when it is complete. */
    private StringBuilder row;

    /**
     * Creates a view that prints to the console.
     */
    public ConsoleView() {
    }

    /**
     * Prints the title and the top line of the table. All columns get the
     * width of the longest text of any position, so the table stays straight.
     *
     * @param world the world
     * @param steps how many steps have been simulated
     * @param most the largest amount of every kind on one position (not needed here)
     */
    @Override
    protected void begin(World world, int steps, Contents most) {
        maxX = world.getMaxX();
        width = Integer.toString(maxX - 1).length();
        for (int x = 0; x < maxX; x++) {
            for (int y = 0; y < world.getMaxY(); y++) {
                width = Math.max(width, describe(new Contents(world.cellAt(x, y))).length());
            }
        }
        labelWidth = Integer.toString(world.getMaxY() - 1).length();
        separator = " ".repeat(labelWidth) + " +" + ("-".repeat(width + 2) + "+").repeat(maxX);

        System.out.println();
        System.out.println("World after " + steps + " steps (" + maxX + " x " + world.getMaxY() + ")");
        System.out.println(separator);
    }

    /**
     * Starts a new row with its number.
     *
     * @param y the row
     */
    @Override
    protected void beginRow(int y) {
        // a whole row is built first and printed at once, printing every
        // position on its own is very slow for big worlds
        row = new StringBuilder();
        row.append(pad(Integer.toString(y), labelWidth, true)).append(" |");
    }

    /**
     * Adds one position to the current row.
     *
     * @param x column
     * @param y row
     * @param contents what is on the position
     */
    @Override
    protected void showPosition(int x, int y, Contents contents) {
        row.append(' ').append(pad(describe(contents), width, false)).append(" |");
    }

    /**
     * Prints the row and the line under it.
     *
     * @param y the row
     */
    @Override
    protected void endRow(int y) {
        System.out.println(row);
        System.out.println(separator);
    }

    /**
     * Prints the column numbers, the legend and the totals.
     *
     * @param world the world
     * @param steps how many steps have been simulated
     */
    @Override
    protected void end(World world, int steps) {
        StringBuilder numbers = new StringBuilder(" ".repeat(labelWidth + 2));
        for (int x = 0; x < maxX; x++) {
            numbers.append(' ').append(pad(Integer.toString(x), width, false)).append("  ");
        }
        System.out.println(numbers);
        System.out.println("A = ants with empty hands, C = ants carrying wood, T = termites,");
        System.out.println("W = good wood, R = rotten wood, . = empty position");
        System.out.println(totals(world, steps));
        System.out.println();
    }

    /**
     * Builds the short text for one position.
     *
     * @param contents what is on the position
     * @return something like "A1C1W2", or "." when empty
     */
    private String describe(Contents contents) {
        if (contents.isEmpty()) {
            return ".";
        }
        StringBuilder sb = new StringBuilder();
        append(sb, 'A', contents.ants - contents.carryingAnts);
        append(sb, 'C', contents.carryingAnts);
        append(sb, 'T', contents.termites);
        append(sb, 'W', contents.wood);
        append(sb, 'R', contents.rottenWood);
        return sb.toString();
    }

    /**
     * Adds a letter and a number to the text, only if the number is not zero.
     *
     * @param sb where to add
     * @param letter kind of thing
     * @param amount how many
     */
    private void append(StringBuilder sb, char letter, int amount) {
        if (amount > 0) {
            sb.append(letter).append(amount);
        }
    }

    /**
     * Fills a text with spaces up to a width.
     *
     * @param text the text
     * @param size the width wanted
     * @param right true to put the spaces on the left (right aligned)
     * @return the padded text
     */
    private String pad(String text, int size, boolean right) {
        String spaces = " ".repeat(Math.max(0, size - text.length()));
        return right ? spaces + text : text + spaces;
    }
}
