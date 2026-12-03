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

    public void setTargets(Profile profile, BigDecimal lowerTarget, BigDecimal upperTarget) throws IOException {
        Objects.requireNonNull(profile, "profile");
        validateTargets(lowerTarget, upperTarget);
        BigDecimal previousLower = profile.getLowerCalorieTarget();
        BigDecimal previousUpper = profile.getUpperCalorieTarget();
        profile.setLowerCalorieTarget(lowerTarget);
        profile.setUpperCalorieTarget(upperTarget);
        try {
            store.save(profile);
        } catch (IOException exception) {
            profile.setLowerCalorieTarget(previousLower);
            profile.setUpperCalorieTarget(previousUpper);
            throw exception;
        }
    }

    public static void validateTargets(BigDecimal lowerTarget, BigDecimal upperTarget) {
        if (lowerTarget == null || lowerTarget.signum() < 0) {
            throw new IllegalArgumentException("Lower calorie target cannot be negative and is required.");
        }
        if (upperTarget == null || upperTarget.signum() < 0) {
            throw new IllegalArgumentException("Upper calorie target cannot be negative and is required.");
        }
        if (lowerTarget.signum() > 0 && upperTarget.signum() > 0
                && lowerTarget.compareTo(upperTarget) > 0) {
            throw new IllegalArgumentException("Lower calorie target must not exceed the upper target.");
        }
    }

    public BigDecimal totalForDate(Profile profile, java.time.LocalDate date) {
        Objects.requireNonNull(profile, "profile");
        Objects.requireNonNull(date, "date");
        return profile.getFoodEntries().stream().filter(entry -> entry.date().equals(date))
                .map(FoodEntry::calories).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public WarningState classify(BigDecimal lowerTarget, BigDecimal upperTarget, BigDecimal total) {
        Objects.requireNonNull(lowerTarget, "lowerTarget");
        Objects.requireNonNull(upperTarget, "upperTarget");
        Objects.requireNonNull(total, "total");
        if (lowerTarget.signum() > 0 && total.compareTo(lowerTarget.multiply(LOWER_BOUND)) < 0) {
            return WarningState.UNDER;
        }
        if (upperTarget.signum() > 0 && total.compareTo(upperTarget.multiply(UPPER_BOUND)) > 0) {
            return WarningState.OVER;
        }
        return WarningState.WITHIN;
    }

    public String warningMessage(BigDecimal lowerTarget, BigDecimal upperTarget, BigDecimal total) {
        return switch (classify(lowerTarget, upperTarget, total)) {
            case UNDER -> "Calorie warning: today's total is below 80% of the lower target.";
            case OVER -> "Calorie warning: today's total is above 120% of the upper target.";
            case WITHIN -> "";
        };
    }

    public static String formatTargetRange(BigDecimal lowerTarget, BigDecimal upperTarget) {
        boolean hasLower = lowerTarget.signum() > 0;
        boolean hasUpper = upperTarget.signum() > 0;
        if (hasLower && hasUpper) {
            return lowerTarget.stripTrailingZeros().toPlainString() + "–"
                    + upperTarget.stripTrailingZeros().toPlainString() + " kcal";
        }
        if (hasLower) return "at least " + lowerTarget.stripTrailingZeros().toPlainString() + " kcal";
        if (hasUpper) return "up to " + upperTarget.stripTrailingZeros().toPlainString() + " kcal";
        return "off";
    }

    public enum WarningState { OVER, WITHIN, UNDER }
}
