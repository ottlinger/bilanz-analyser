package de.aikiit.bilanzanalyser.entity;

import lombok.Getter;

import java.util.Arrays;
import java.util.Optional;

/**
 * Known ODS worksheets supported by the application together with their {@link AnalysisType} and {@link ColumnLayout}.
 */
@Getter
public enum Worksheet {
    AUSGABEN("Ausgaben", AnalysisType.EXPENSE, ColumnLayout.SHOP_PAYMENT_CATEGORY),
    EINNAHMEN("Einnahmen", AnalysisType.INCOME, ColumnLayout.CATEGORY_PAYMENT),
    HAUS_NK("HausNK", AnalysisType.EXPENSE, ColumnLayout.CATEGORY_PAYMENT),
    REGELMAESSIGE_AUSGABEN("regelmäßige Ausgaben", AnalysisType.EXPENSE, ColumnLayout.SHOP_PAYMENT_CATEGORY);

    /**
     * Defines how columns 3..5 are mapped after Date (0), Amount (1), Description (2).
     */
    @Getter
    public enum ColumnLayout {
        /** Column 3: Shop, Column 4: Payment, Column 5: Category (6 columns) */
        SHOP_PAYMENT_CATEGORY(6),
        /** Column 3: Category, Column 4: Payment (5 columns, no shop column) */
        CATEGORY_PAYMENT(5);

        private final int columnCount;

        ColumnLayout(final int columnCount) {
            this.columnCount = columnCount;
        }
    }

    private final String sheetName;
    private final AnalysisType analysisType;
    private final ColumnLayout columnLayout;

    Worksheet(final String sheetName, final AnalysisType analysisType, final ColumnLayout columnLayout) {
        this.sheetName = sheetName;
        this.analysisType = analysisType;
        this.columnLayout = columnLayout;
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
