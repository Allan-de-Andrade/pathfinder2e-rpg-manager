package com.allan.rpg_manager.domains.characterDomain;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** A monetary amount in one of the four Pathfinder coin denominations. */
public class Money {
    @Getter
    public enum MoneyCategory {
        COPPER(1),
        SILVER(10),
        GOLD(100),
        PLATINUM(1_000);

        private final int copperValue;

        MoneyCategory(int copperValue) {
            this.copperValue = copperValue;
        }

    }

    @Getter
    private final int value;
    private final MoneyCategory category;

    public MoneyCategory getCategory() { return category; }

    public Money(int value, MoneyCategory category) {
        if (value < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        this.value = value;
        this.category = Objects.requireNonNull(category, "Price category is required");
    }

    /** Converts this amount to the requested denomination without losing precision. */
    public BigDecimal convertTo(MoneyCategory targetCategory) {
        Objects.requireNonNull(targetCategory, "Target category is required");
        return BigDecimal.valueOf(value)
                .multiply(BigDecimal.valueOf(category.getCopperValue()))
                .divide(BigDecimal.valueOf(targetCategory.getCopperValue()), 2, RoundingMode.UNNECESSARY);
    }

    /** Returns the exact equivalent amount in copper pieces. */
    public long toCopperPieces() {
        return (long) value * category.getCopperValue();
    }

    public Money subtract(Money cost) {
        Objects.requireNonNull(cost, "Cost is required");
        long remaining = toCopperPieces() - cost.toCopperPieces();
        if (remaining < 0) throw new IllegalArgumentException("Not enough money");
        if (remaining > Integer.MAX_VALUE) throw new IllegalArgumentException("Money amount is too large");
        return new Money((int) remaining, MoneyCategory.COPPER);
    }
}
