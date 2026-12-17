package de.aikiit.bilanzanalyser.api;

import java.util.Locale;
import java.util.Optional;

public enum EntityType {
    BILANZ_ROWS("bilanz-rows", "Bilanz rows"),
    CATEGORIES("categories", "Categories"),
    PAYMENT("payment", "Payment"),
    SHOP("shop", "Shop"),
    SOURCE("source", "Source");

    private final String key;
    private final String label;

    EntityType(final String key, final String label) {
        this.key = key;
        this.label = label;
    }

    public String getKey() {
        return key;
    }

    public String getLabel() {
        return label;
    }

    public static Optional<EntityType> fromString(final String raw) {
        if (raw == null || raw.isBlank()) {
            return Optional.empty();
        }
        String normalized = raw.trim().toLowerCase(Locale.ROOT).replace('_', '-').replace(' ', '-');
        for (EntityType type : values()) {
            if (type.key.equals(normalized)) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }
}
