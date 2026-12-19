package epl132.assignment3.view;

import java.awt.Color;
import java.awt.Font;

import epl132.assignment3.model.World;

/**
 * Draws the world with StdDraw. Every position is a square split in four:
 * ants (top left), termites (top right), good wood (bottom left) and
 * rotten wood (bottom right). The more of something there is on a position,
 * the stronger its colour. When the squares are big enough the exact amount
 * is also written inside, and a yellow dot marks ants that carry wood.
 */
public class GraphicView extends WorldView {

    /** Largest size in pixels the grid may take. */
    private static final int MAX_GRID_PIXELS = 720;
    /** Largest size in pixels of one position. */
    private static final double MAX_CELL_PIXELS = 90;
    /** Height in pixels of the legend under the grid. */
    private static final int LEGEND_PIXELS = 70;
    /** Narrowest window, so that the legend always fits. */
    private static final int MIN_CANVAS_WIDTH = 560;
    /** Colour of a position with nothing on it. */
    private static final Color EMPTY = new Color(246, 246, 246);
    /** Colour of the dot that marks ants carrying wood. */
    private static final Color CARRY_MARK = new Color(255, 200, 0);

    /**
     * The four things drawn on every position. Each constant knows its
     * colour, its quarter and how to read its amount, so drawing a position
     * is just one loop over the values.
     */
    private enum Layer {
        /** Ants, carrying or not. */
        ANTS("Ants", new Color(200, 40, 40), 0, 1) {
            @Override
            int amount(Contents c) {
                return c.ants;
            }
        },
        /** Termites. */
        TERMITES("Termites", new Color(40, 80, 200), 1, 1) {
            @Override
            int amount(Contents c) {
                return c.termites;
            }
        },
        /** Good wood. */
        WOOD("Good wood", new Color(150, 95, 30), 0, 0) {
            @Override
            int amount(Contents c) {
                return c.wood;
            }
        },
        /** Rotten wood. */
        ROTTEN("Rotten wood", new Color(70, 140, 60), 1, 0) {
            @Override
            int amount(Contents c) {
                return c.rottenWood;
            }
        };

        /** Name written in the legend. */
        private final String label;
        /** Full colour, used for the position with the most. */
        private final Color color;
        /** 0 for the left quarter, 1 for the right. */
        private final int qx;
        /** 0 for the bottom quarter, 1 for the top. */
        private final int qy;

        /**
         * Creates a layer.
         *
         * @param label legend text
         * @param color full colour
         * @param qx horizontal quarter
         * @param qy vertical quarter
         */
        Layer(String label, Color color, int qx, int qy) {
            this.label = label;
            this.color = color;
            this.qx = qx;
            this.qy = qy;
        }

        /**
         * Reads the amount of this layer from the contents of a position.
         *
         * @param c contents of a position
         * @return the amount
         */
        abstract int amount(Contents c);
    }

    /** Size of one position in pixels (can be less than one for huge worlds). */
    private double cellPx;
    /** Width of the window in grid units. */
    private double unitsWide;
    /** Height of the legend in grid units. */
    private double legendUnits;
    /** Largest amounts on one position, used to scale the colours. */
    private Contents most;
    /** Size of the world being drawn. */
    private int maxX, maxY;

    /**
     * Creates a view that draws in a StdDraw window.
     */
    public GraphicView() {
    }

    /**
     * Opens the window, sets the scale so that one position is one unit,
     * and paints the whole grid in the empty colour.
     *
     * @param world the world
     * @param steps how many steps have been simulated
     * @param most the largest amount of every kind on one position
     */
    @Override
    protected void begin(World world, int steps, Contents most) {
        this.most = most;
        maxX = world.getMaxX();
        maxY = world.getMaxY();

        cellPx = Math.min(MAX_CELL_PIXELS, (double) MAX_GRID_PIXELS / Math.max(maxX, maxY));
        int width = Math.max(MIN_CANVAS_WIDTH, (int) Math.ceil(maxX * cellPx));
        int height = (int) Math.ceil(maxY * cellPx) + LEGEND_PIXELS;
        unitsWide = width / cellPx;
        legendUnits = LEGEND_PIXELS / cellPx;

        StdDraw.setCanvasSize(width, height);
        StdDraw.setXscale(0, unitsWide);
        StdDraw.setYscale(-legendUnits, maxY);
        StdDraw.show(0); // draw off screen, everything appears at the end
        StdDraw.clear(StdDraw.WHITE);

        StdDraw.setPenColor(EMPTY);
        StdDraw.filledRectangle(maxX / 2.0, maxY / 2.0, maxX / 2.0, maxY / 2.0);
        StdDraw.setFont(new Font("SansSerif", Font.BOLD, Math.max(9, (int) cellPx / 6)));
    }

    /**
     * Paints the four quarters of one position. Squares smaller than a
     * pixel are drawn by StdDraw as one pixel, so nothing gets lost even
     * in a huge world.
     *
     * @param x column
     * @param y row
     * @param contents what is on the position
     */
    @Override
    protected void showPosition(int x, int y, Contents contents) {
        if (contents.isEmpty()) {
            return; // already painted in begin()
        }

        for (Layer layer : Layer.values()) {
            int amount = layer.amount(contents);
            if (amount == 0) {
                continue;
            }
            double cx = x + 0.25 + 0.5 * layer.qx;
            double cy = y + 0.25 + 0.5 * layer.qy;

            Color fill = shade(layer.color, amount, layer.amount(most));
            StdDraw.setPenColor(fill);
            StdDraw.filledSquare(cx, cy, 0.25);

            if (cellPx >= 48) {
                // dark text on light squares, white text on dark ones
                int brightness = (fill.getRed() * 3 + fill.getGreen() * 6 + fill.getBlue()) / 10;
                StdDraw.setPenColor(brightness > 140 ? StdDraw.BLACK : StdDraw.WHITE);
                StdDraw.text(cx, cy, Integer.toString(amount));
            }
        }

        if (contents.carryingAnts > 0 && cellPx >= 10) {
            StdDraw.setPenColor(CARRY_MARK);
            StdDraw.filledCircle(x + 0.08, y + 0.92, 0.06);
        }
    }

    /**
     * Draws the grid lines and the legend, then shows the picture.
     *
     * @param world the world
     * @param steps how many steps have been simulated
     */
    @Override
    protected void end(World world, int steps) {
        // with tiny positions the lines would cover everything
        if (cellPx >= 5) {
            StdDraw.setPenColor(StdDraw.GRAY);
            for (int i = 0; i <= maxX; i++) {
                StdDraw.line(i, 0, i, maxY);
            }
            for (int j = 0; j <= maxY; j++) {
                StdDraw.line(0, j, maxX, j);
            }
        }

        StdDraw.setFont(new Font("SansSerif", Font.PLAIN, 13));
        double half = legendUnits * 0.12;
        double rowY = -legendUnits * 0.3;
        double slot = unitsWide / Layer.values().length;
        for (Layer layer : Layer.values()) {
            double sx = slot * layer.ordinal() + 2 * half;
            StdDraw.setPenColor(layer.color);
            StdDraw.filledSquare(sx, rowY, half);
            StdDraw.setPenColor(StdDraw.BLACK);
            StdDraw.textLeft(sx + 2 * half, rowY, layer.label);
        }
        StdDraw.textLeft(2 * half, -legendUnits * 0.75, totals(world, steps));

        StdDraw.show();
    }

    /**
     * Mixes a colour with white depending on the amount. The position with
     * the most gets the full colour, a single item a lighter version of it.
     *
     * @param base the full colour
     * @param amount amount on this position
     * @param largest largest amount on any position
     * @return the colour to paint with
     */
    private Color shade(Color base, int amount, int largest) {
        double t = 0.4 + 0.6 * amount / largest;
        int r = (int) Math.round(255 + (base.getRed() - 255) * t);
        int g = (int) Math.round(255 + (base.getGreen() - 255) * t);
        int b = (int) Math.round(255 + (base.getBlue() - 255) * t);
        return new Color(r, g, b);
    }
}
