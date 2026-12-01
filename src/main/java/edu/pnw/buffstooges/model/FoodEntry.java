package edu.pnw.buffstooges.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** A dated food log entry owned by one profile. Nutrient values are stored as entered. */
public record FoodEntry(UUID id, LocalDate date, String name, BigDecimal calories,
                        BigDecimal carbohydrates, BigDecimal protein, BigDecimal fat) {
}
