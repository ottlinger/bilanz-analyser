package de.aikiit.bilanzanalyser.analyse;

import java.math.BigDecimal;
import java.util.List;

public record YearlyAnalysisData(
        List<String> months,
        List<CategorySeries> series
) {
    public record CategorySeries(String name, List<BigDecimal> data) {
    }
}
