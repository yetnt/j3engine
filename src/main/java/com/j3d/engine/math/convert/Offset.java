package com.j3d.engine.math.convert;

import com.j3d.engine.math.CartesianPoint;
import com.j3d.engine.math.ScreenPoint;
import io.github.yetnt.utils.tuple.MutablePair;
import io.github.yetnt.utils.tuple.SamePair;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

/**
 * A simple immutable class which stores an {@code X} and {@code Y} offset when converting
 * between {@link ScreenPoint} and {@link CartesianPoint} using their offset overloads.
 * @see ConversionWithOffset
 * @see ScreenPoint#toPoint(ConversionWithOffset)
 * @see CartesianPoint#toScreen(ConversionWithOffset)
 * @author Lehlogonolo Poole
 */
public class Offset extends SamePair<Number> {

    /**
     * A constant identical to instantiating the class with 0 as both values.
     */
    public static final Offset ZERO = new Offset(0, 0);

    /**
     * Default Constructor
     * @param x The X offset
     * @param y The Y offset
     */
    public Offset(int x, int y) {
        super(x, y);
    }
    public Offset(double x, double y) {
        super(x, y);
    }

    /**
     * Constructor from a same pair of integers
     * @param samePair The same pair
     */
    public Offset(@NotNull SamePair<Integer> samePair) {
        super(samePair.getFirst(), samePair.getSecond());
    }

    /**
     * Returns the X offset
     * @return The X offset component
     */
    public int getXIntOffset() {
        return first.intValue();
    }

    /**
     * Returns the Y offset
     * @return The Y offset component
     */
    public int getYIntOffset() {
        return second.intValue();
    }
    /**
     * Returns the X offset
     * @return The X offset component
     */
    public double getXDoubleOffset() {
        return first.doubleValue();
    }

    /**
     * Returns the Y offset
     * @return The Y offset component
     */
    public double getYDoubleOffset() {
        return second.doubleValue();
    }

    /**
     * Creates an {@link Offset} immutable class from a {@link MutablePair} who's types are both {@link Integer}
     * @param mutablePair The mutable pair of integers
     * @return A new immutable {@link Offset} instance
     * @param <T> The type held by the MutablePair, in this case it has to be an {@link Integer}
     */
    @NotNull
    @Contract("_ -> new")
    public static <T extends Integer> Offset fromMutableIntPair(@NotNull MutablePair<T, T> mutablePair) {
        return new Offset(mutablePair.getFirst(), mutablePair.getSecond());
    }
    @NotNull
    @Contract("_ -> new")
    public static <T extends Double> Offset fromMutableDoublePair(@NotNull MutablePair<T, T> mutablePair) {
        return new Offset(mutablePair.getFirst(), mutablePair.getSecond());
    }
}
