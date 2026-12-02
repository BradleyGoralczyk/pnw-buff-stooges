package edu.pnw.buffstooges.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class BmiCalculatorTest {
    @Test
    void calculatesMetricAndImperialEquivalentMeasurementsAndRoundsToOneDecimal() {
        var metric = BmiCalculator.calculate(180, 81);
        var imperial = BmiCalculator.calculateImperial(180 / 2.54, 81 * 2.2046226218);
        assertEquals(25.0, metric.value(), 0.05);
        assertEquals(metric.value(), imperial.value(), 0.01);
        assertEquals(metric.formatted(), imperial.formatted());
        assertEquals("BMI: 25.0 (Normal)", metric.formatted());
    }

    @Test
    void classifiesEachBoundary() {
        assertEquals(BmiCalculator.Category.UNDERWEIGHT, BmiCalculator.calculate(100, 18.49).category());
        assertEquals(BmiCalculator.Category.NORMAL, BmiCalculator.calculate(100, 18.5).category());
        assertEquals(BmiCalculator.Category.NORMAL, BmiCalculator.calculate(100, 24.99).category());
        assertEquals(BmiCalculator.Category.NORMAL, BmiCalculator.calculate(100, 25).category());
        assertEquals(BmiCalculator.Category.OVERWEIGHT, BmiCalculator.calculate(100, 25.01).category());
        assertEquals(BmiCalculator.Category.OVERWEIGHT, BmiCalculator.calculate(100, 29.99).category());
        assertEquals(BmiCalculator.Category.OBESE, BmiCalculator.calculate(100, 30).category());
    }

    @Test
    void rejectsNonpositiveOrNonfiniteMeasurements() {
        assertThrows(IllegalArgumentException.class, () -> BmiCalculator.calculate(0, 70));
        assertThrows(IllegalArgumentException.class, () -> BmiCalculator.calculate(170, -1));
        assertThrows(IllegalArgumentException.class, () -> BmiCalculator.calculate(Double.NaN, 70));
    }
}
