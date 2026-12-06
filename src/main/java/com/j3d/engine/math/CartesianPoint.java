package com.j3d.engine.math;

import com.j3d.engine.math.convert.Conversion;
import com.j3d.engine.math.convert.ConversionWithOffset;
import com.j3d.engine.math.matrix.Vector3;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;

/**
 * CartesianPoint, not to be confused with {@link ScreenPoint}, represents
 * a point in 2D space.
 * (On the Cartesian AxisPlane, where (0, 0) is the centre of the window.)
 * <p>
 * All 2d points should be calculated in {@link CartesianPoint}, but when you
 * want to show it on the screen, converted to a {@link ScreenPoint}
 * @author Lehlogonolo Poole
 * @see ScreenPoint
 * @see #toScreen()
 * @see BasePoint
 * @see Vector3
 */
public final class CartesianPoint extends BasePoint<Double> {

    /**
     * used for comparing double values without running into
     * floating point errors.
     */
    private static final double EPSILON = 0.01;

    /**
     * Default Constructor.
     * Constructs a null CartesianPoint. This is probably a bad idea.
     */
    public CartesianPoint() {
        super(null, null);
    }

    /**
     * If this Cartesian Point is empty
     * @return boolean
     */
    public boolean isNotEmpty() {
        return x != null || y != null;
    }

    /**
     * Constructor with X and Y
     * @param X X-coordiante
     * @param Y Y-coordinate
     */
    public CartesianPoint(double X, double Y) {
        super(X, Y);
    }

    /**
     * Converts the Cartesian Point to a {@link ScreenPoint} using the global properties
     * defined by {@link Conversion#global()}
     * @return A ScreenPoint
     */
    @Contract(pure = true)
    public ScreenPoint toScreen() {
        return toScreen(
                Conversion.global()
        );
    }
    
    /**
     * Converts the Cartesian Point to a {@link ScreenPoint} using provided properties
     * @param conversion The conversion properties
     * @return A ScreenPoint representing the converted coordinates.
     * @implNote This is just a wrapper over {{@link #toScreen(ConversionWithOffset)}}
     */
    public ScreenPoint toScreen(Conversion conversion) {
        return toScreen(ConversionWithOffset.from(conversion));
    }

    /**
     * Converts the Cartesian Point to a {@link ScreenPoint} using the provided properties.
     * @param conversion The conversion properties
     * @return A sScreenPoint representing the converted coordinates
     */
    @Contract(pure = true)
    public ScreenPoint toScreen(@NotNull ConversionWithOffset conversion) {
        double adjustedX = (x + conversion.offset().getXIntOffset()) * conversion.scale();
        double adjustedY = (y + conversion.offset().getYIntOffset()) * conversion.scale();

        int screenX = (int) (adjustedX + (double) conversion.size().width / 2);
        int screenY = (int) ((double) conversion.size().height / 2 - adjustedY);

        return new ScreenPoint(screenX, screenY);
    }

    /**
     * Converts a 2-dimensional array into a cartesian point.
     * <p>
     * Generally used by Jaiva Implementation where points can be represented by [X, Y]
     * @param arr The array.
     * @return The new cartesian point
     */
    @NotNull
    @Contract("null -> fail")
    public static CartesianPoint fromList(ArrayList<? extends Number> arr) {
        if (arr == null || arr.size() != 2) {
            throw new IllegalArgumentException("Input list must contain exactly 2 numbers.");
        }
        // Use doubleValue() to preserve floating-point precision
        return new CartesianPoint(arr.get(0).doubleValue(), arr.get(1).doubleValue());
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
    
    

    /**
     * Reverse of {@link CartesianPoint#fromList(ArrayList)}
     * @return A 2 Dimensional ArrayList of doubles.
     */
    public ArrayList<Double> toArray() {
        return new ArrayList<>(Arrays.asList(x, y));
    }

    @Override
    public String toString() {
        return ("{" + x + "; " + y + "}");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof CartesianPoint other)) return false;
        return Math.abs(x - other.x) < EPSILON && Math.abs(y - other.y) < EPSILON;
    }

    @Override
    public int hashCode() {
        // Use the same epsilon rounding for consistent hashing
        return Objects.hash(Math.round(x / EPSILON), Math.round(y / EPSILON));
    }

    /**
     * Calculates the distance between this point and another point.
     * @param other The other point.
     * @return The distance.
     */
    public double distanceTo(@NotNull CartesianPoint other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Calculates the distance between this point and another point without the square root.
     * @param other The other point.
     * @return The distance.
     */
    public double distanceSquaredTo(@NotNull CartesianPoint other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return dx * dx + dy * dy;
    }

    public String friendlyString() {
        return String.format("(%.2f, %.2f)", x, y);
    }
}
