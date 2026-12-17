package de.aikiit.bilanzanalyser.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BilanzRowOverview(
        Long id,
        LocalDate date,
        BigDecimal amount,
        String description,
        String category,
        String shop,
        String payment,
        String source
) {
}
