package edu.pnw.buffstooges.service;

import edu.pnw.buffstooges.model.FoodEntry;
import edu.pnw.buffstooges.model.Profile;
import edu.pnw.buffstooges.storage.ProfileStore;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;

/** Daily calorie target persistence and warning calculations. */
public class CalorieTargetService {
    private static final BigDecimal LOWER_BOUND = new BigDecimal("0.8");
    private static final BigDecimal UPPER_BOUND = new BigDecimal("1.2");
    private final ProfileStore store;

    public CalorieTargetService(ProfileStore store) {
        this.store = Objects.requireNonNull(store, "store");
    }

    public void setTarget(Profile profile, BigDecimal target) throws IOException {
        Objects.requireNonNull(profile, "profile");
        if (target == null || target.signum() < 0) {
            throw new IllegalArgumentException("Calorie target cannot be negative and is required.");
        }
        BigDecimal previous = profile.getDailyCalorieTarget();
        profile.setDailyCalorieTarget(target);
        try {
            store.save(profile);
        } catch (IOException exception) {
            profile.setDailyCalorieTarget(previous);
            throw exception;
        }
    }

    public BigDecimal totalForDate(Profile profile, java.time.LocalDate date) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(date, "date");
        return profile.getFoodEntries().stream().filter(entry -> entry.date().equals(date))
                .map(FoodEntry::calories).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public boolean hasWarning(BigDecimal target, BigDecimal total) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(total, "total");
        return target.signum() > 0
                && (total.compareTo(target.multiply(LOWER_BOUND)) < 0
                || total.compareTo(target.multiply(UPPER_BOUND)) > 0);
    }

    public String warningMessage(BigDecimal target, BigDecimal total) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(total, "total");
        if (target.signum() <= 0) return "";
        if (total.compareTo(target.multiply(LOWER_BOUND)) < 0) {
            return "Calorie warning: today's total is below 80% of your daily target.";
        }
        if (total.compareTo(target.multiply(UPPER_BOUND)) > 0) {
            return "Calorie warning: today's total is above 120% of your daily target.";
        }
        return "";
    }
}
