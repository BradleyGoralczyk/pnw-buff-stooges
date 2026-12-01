package edu.pnw.buffstooges.model;

import java.util.Objects;

/** Converts values at input and display boundaries; profile values are kept in centimeters and kilograms. */
public final class MeasurementConverter {
    private static final double INCHES_PER_CENTIMETER = 1 / 2.54;
    private static final double POUNDS_PER_KILOGRAM = 2.2046226218;

    private MeasurementConverter() {
    }

    public static double convertHeight(double value, Profile.UnitPreference from,
                                       Profile.UnitPreference to) {
        requireFinite(value);
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (from == to) return value;
        return from == Profile.UnitPreference.METRIC
                ? value * INCHES_PER_CENTIMETER
                : value / INCHES_PER_CENTIMETER;
    }

    public static double convertWeight(double value, Profile.UnitPreference from,
                                       Profile.UnitPreference to) {
        requireFinite(value);
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        if (from == to) return value;
        return from == Profile.UnitPreference.METRIC
                ? value * POUNDS_PER_KILOGRAM
                : value / POUNDS_PER_KILOGRAM;
    }

    private static void requireFinite(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Measurement must be finite.");
    }
}
