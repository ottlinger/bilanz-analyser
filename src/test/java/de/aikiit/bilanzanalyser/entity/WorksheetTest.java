package de.aikiit.bilanzanalyser.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WorksheetTest {

    @Test
    void worksheetTypesAreConfiguredCorrectly() {
        assertThat(Worksheet.AUSGABEN.getSheetName()).isEqualTo("Ausgaben");
        assertThat(Worksheet.AUSGABEN.getAnalysisType()).isEqualTo(AnalysisType.EXPENSE);
        assertThat(Worksheet.AUSGABEN.isExpense()).isTrue();
        assertThat(Worksheet.AUSGABEN.isIncome()).isFalse();
        assertThat(Worksheet.AUSGABEN.getColumnLayout()).isEqualTo(Worksheet.ColumnLayout.SHOP_PAYMENT_CATEGORY);
        assertThat(Worksheet.AUSGABEN.getColumnLayout().getColumnCount()).isEqualTo(6);

        assertThat(Worksheet.EINNAHMEN.getSheetName()).isEqualTo("Einnahmen");
        assertThat(Worksheet.EINNAHMEN.getAnalysisType()).isEqualTo(AnalysisType.INCOME);
        assertThat(Worksheet.EINNAHMEN.isIncome()).isTrue();
        assertThat(Worksheet.EINNAHMEN.isExpense()).isFalse();
        assertThat(Worksheet.EINNAHMEN.getColumnLayout()).isEqualTo(Worksheet.ColumnLayout.CATEGORY_PAYMENT);
        assertThat(Worksheet.EINNAHMEN.getColumnLayout().getColumnCount()).isEqualTo(5);

        assertThat(Worksheet.HAUS_NK.getSheetName()).isEqualTo("HausNK");
        assertThat(Worksheet.HAUS_NK.getAnalysisType()).isEqualTo(AnalysisType.EXPENSE);
        assertThat(Worksheet.HAUS_NK.isExpense()).isTrue();
        assertThat(Worksheet.HAUS_NK.getColumnLayout()).isEqualTo(Worksheet.ColumnLayout.CATEGORY_PAYMENT);
        assertThat(Worksheet.HAUS_NK.getColumnLayout().getColumnCount()).isEqualTo(5);

        assertThat(Worksheet.REGELMAESSIGE_AUSGABEN.getSheetName()).isEqualTo("regelmäßige Ausgaben");
        assertThat(Worksheet.REGELMAESSIGE_AUSGABEN.isExpense()).isTrue();
        assertThat(Worksheet.REGELMAESSIGE_AUSGABEN.getColumnLayout()).isEqualTo(Worksheet.ColumnLayout.CATEGORY_PAYMENT);
        assertThat(Worksheet.REGELMAESSIGE_AUSGABEN.getColumnLayout().getColumnCount()).isEqualTo(5);
    }

    @Test
    void fromSheetNameResolvesKnownWorksheets() {
        assertThat(Worksheet.fromSheetName("Ausgaben")).contains(Worksheet.AUSGABEN);
        assertThat(Worksheet.fromSheetName("Einnahmen")).contains(Worksheet.EINNAHMEN);
        assertThat(Worksheet.fromSheetName("HausNK")).contains(Worksheet.HAUS_NK);
        assertThat(Worksheet.fromSheetName("regelmäßige Ausgaben")).contains(Worksheet.REGELMAESSIGE_AUSGABEN);
    }

    @Test
    void fromSheetNameReturnsEmptyForUnknownOrNull() {
        assertThat(Worksheet.fromSheetName("Unknown")).isEmpty();
        assertThat(Worksheet.fromSheetName(null)).isEmpty();
    }
}
