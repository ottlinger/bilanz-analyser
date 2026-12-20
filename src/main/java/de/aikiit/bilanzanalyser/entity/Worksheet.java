package de.aikiit.bilanzanalyser.entity;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * Known ODS worksheets supported by the application together with their {@link AnalysisType}.
 */
@Getter
public enum Worksheet {
    AUSGABEN("Ausgaben", AnalysisType.EXPENSE),
    EINNAHMEN("Einnahmen", AnalysisType.INCOME),
    HAUS_NK("HausNK", AnalysisType.EXPENSE),
    REGELMAESSIGE_AUSGABEN("regelmäßige Ausgaben", AnalysisType.EXPENSE);

    private final String sheetName;
    private final AnalysisType analysisType;

    Worksheet(final String sheetName, final AnalysisType analysisType) {
        this.sheetName = sheetName;
        this.analysisType = analysisType;
    }

    public boolean isIncome() {
        return analysisType == AnalysisType.INCOME;
    }

    public boolean isExpense() {
        return analysisType == AnalysisType.EXPENSE;
    }

    public static Optional<Worksheet> fromSheetName(final String sheetName) {
        if (sheetName == null) {
            return Optional.empty();
        }
        return Arrays.stream(values())
                .filter(w -> w.sheetName.equals(sheetName))
                .findFirst();
    }
}
