package de.aikiit.bilanzanalyser.analyse;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CategoryEntry(
        LocalDate date,
        BigDecimal amount,
        String description,
        String shop,
        String payment,
        String category
) {
}
