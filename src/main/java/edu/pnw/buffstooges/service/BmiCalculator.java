package edu.pnw.buffstooges.service;

import java.util.Locale;

/** Calculates BMI from profile measurements stored in centimeters and kilograms. */
public final class BmiCalculator {
    private BmiCalculator() { }

    public static Result calculate(double heightCentimeters, double weightKilograms) {
        if (!Double.isFinite(heightCentimeters) || heightCentimeters <= 0) {
            throw new IllegalArgumentException("Height must be a positive finite number.");
        }
        if (!Double.isFinite(weightKilograms) || weightKilograms <= 0) {
            throw new IllegalArgumentException("Weight must be a positive finite number.");
        }
        return classify(weightKilograms / Math.pow(heightCentimeters / 100.0, 2));
    }

    /** Calculates BMI using the SRS imperial formula (pounds / inches² × 703). */
    public static Result calculateImperial(double heightInches, double weightPounds) {
        if (!Double.isFinite(heightInches) || heightInches <= 0) {
            throw new IllegalArgumentException("Height must be a positive finite number.");
        }
        if (!Double.isFinite(weightPounds) || weightPounds <= 0) {
            throw new IllegalArgumentException("Weight must be a positive finite number.");
        }
        return classify(weightPounds / Math.pow(heightInches, 2) * 703.0);
    }

    private static Result classify(double bmi) {
        Category category = bmi < 18.5 && !atBoundary(bmi, 18.5) ? Category.UNDERWEIGHT
                : bmi <= 25.0 || atBoundary(bmi, 25.0) ? Category.NORMAL
                : bmi < 30.0 && !atBoundary(bmi, 30.0) ? Category.OVERWEIGHT : Category.OBESE;
        return new Result(bmi, category);
    }

    private static boolean atBoundary(double value, double boundary) {
        return Math.abs(value - boundary) < 1e-10;
    }

    public record Result(double value, Category category) {
        public String formatted() { return String.format(Locale.ROOT, "BMI: %.1f (%s)", value, category.label); }
    }

    public enum Category {
        UNDERWEIGHT("Underweight"), NORMAL("Normal"), OVERWEIGHT("Overweight"), OBESE("Obese");
        private final String label;
        Category(String label) { this.label = label; }
        @Override public String toString() { return label; }
    }
}
