package de.aikiit.bilanzanalyser.analyse;

import java.util.Locale;
import java.util.Optional;

public enum AnalyseDimension {
    CATEGORY,
    SHOP,
    PAYMENT,
    DESCRIPTION;

    public static Optional<AnalyseDimension> fromString(final String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(AnalyseDimension.valueOf(value.trim().toUpperCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
