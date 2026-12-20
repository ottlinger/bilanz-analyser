package de.aikiit.bilanzanalyser.reader;

import de.aikiit.bilanzanalyser.entity.BilanzRow;
import de.aikiit.bilanzanalyser.entity.Worksheet;
import org.junit.jupiter.api.Test;
import org.odftoolkit.odfdom.doc.OdfDocument;
import org.odftoolkit.odfdom.doc.OdfSpreadsheetDocument;
import org.odftoolkit.odfdom.doc.table.OdfTable;
import org.odftoolkit.odfdom.doc.table.OdfTableRow;

import java.math.BigDecimal;
import java.time.LocalDate;

import static de.aikiit.bilanzanalyser.reader.BilanzRowParser.cleanUpAmount;
import static de.aikiit.bilanzanalyser.reader.BilanzRowParser.fromOdfTableRow;
import static org.assertj.core.api.Assertions.assertThat;

class BilanzRowParserTest {

    private static final String SPENDING = "Ausgaben";

    // TODO simplify once https://github.com/tdf/odftoolkit/pull/456 is merged, 2026-12-18
    private static OdfTableRow createExampleRow(String dateValue, boolean withAmount) throws Exception {
        try (OdfDocument document = OdfSpreadsheetDocument.newSpreadsheetDocument()) {
            OdfTable t = OdfTable.newTable(document, 5, 6);
            t.setTableName("Ausgaben");
            assertThat(t.getRowCount()).isEqualTo(5);

            OdfTableRow newRow = t.getRowByIndex(0);
            assertThat(newRow.getCellCount()).isEqualTo(6);

            for (int i = 0; i < newRow.getCellCount(); i++) {
                assertThat(newRow.getCellByIndex(0)).isNotNull();
            }

            newRow.getCellByIndex(0).setStringValue(dateValue);
            if (withAmount) {
                newRow.getCellByIndex(1).setStringValue("12.000,34 €");
            } else {
                newRow.getCellByIndex(1).setStringValue("0,00 €");
            }
            newRow.getCellByIndex(2).setStringValue("Just a test row");
            newRow.getCellByIndex(3).setStringValue("ReWe");
            newRow.getCellByIndex(4).setStringValue("EC");
            newRow.getCellByIndex(5).setStringValue("Lebensmittel");
            return newRow;
        }
    }

    @Test
    void fromOdfTableRowNPESafe() throws Exception {
        assertThat(fromOdfTableRow(null, SPENDING)).isEmpty();
        assertThat(fromOdfTableRow(createExampleRow("2025-10-02", true), SPENDING)).isPresent().contains(BilanzRow.builder() //
                .date(LocalDate.parse("2025-10-02")) //
                .amount(new BigDecimal("12000.34")) //
                .description("Just a test row") //
                .shop("ReWe").payment("EC").category("Lebensmittel").source(SPENDING).build());
    }

    @Test
    void fromOdfTableRowWithOutAmountIsSkipped() throws Exception {
        assertThat(fromOdfTableRow(createExampleRow("1969-07-02", false), SPENDING)).isEmpty();
    }

    @Test
    void fromOdfTableRowSpecialDateHandlingMappedToDefault() throws Exception {
        for (String date : new String[]{null, "?", " ?  ", " "}) {
            assertThat(fromOdfTableRow(createExampleRow(date, true), SPENDING)).isPresent().contains(BilanzRow.builder() //
                    .date(BilanzRow.FALLBACK_DATE) //
                    .amount(new BigDecimal("12000.34")) //
                    .description("Just a test row") //
                    .shop("ReWe").payment("EC").category("Lebensmittel").source(SPENDING).build());
        }
    }

    @Test
    void fromOdfTableRowHausNkUsesIncomeColumnLayoutWithoutShop() throws Exception {
        try (OdfDocument document = OdfSpreadsheetDocument.newSpreadsheetDocument()) {
            OdfTable table = OdfTable.newTable(document, 2, 5);
            table.setTableName(Worksheet.HAUS_NK.getSheetName());

            OdfTableRow row = table.getRowByIndex(0);
            row.getCellByIndex(0).setStringValue("2026-01-07");
            row.getCellByIndex(1).setStringValue("126,29 €");
            row.getCellByIndex(2).setStringValue("VEMA Konzept Basler");
            row.getCellByIndex(3).setStringValue("Haftpflichtversicherung");
            row.getCellByIndex(4).setStringValue("Überwiesen");

            assertThat(fromOdfTableRow(row, Worksheet.HAUS_NK.getSheetName())).isPresent().contains(BilanzRow.builder()
                    .date(LocalDate.parse("2026-01-07"))
                    .amount(new BigDecimal("126.29"))
                    .description("VEMA Konzept Basler")
                    .category("Haftpflichtversicherung")
                    .payment("Überwiesen")
                    .source(Worksheet.HAUS_NK.getSheetName())
                    .build());
        }
    }

    @Test
    void fromOdfTableRowWithTooFewColumnsIsSkipped() throws Exception {
        try (OdfDocument document = OdfSpreadsheetDocument.newSpreadsheetDocument()) {
            OdfTable table = OdfTable.newTable(document, 2, 4);
            OdfTableRow row = table.getRowByIndex(0);
            row.getCellByIndex(0).setStringValue("2026-01-07");
            row.getCellByIndex(1).setStringValue("126,29 €");
            row.getCellByIndex(2).setStringValue("VEMA Konzept Basler");
            row.getCellByIndex(3).setStringValue("Haftpflichtversicherung");

            assertThat(fromOdfTableRow(row, Worksheet.HAUS_NK.getSheetName())).isEmpty();
        }
    }

    @Test
    void cleanUpAmountParsing() {
        assertThat(cleanUpAmount(null)).isNull();
        assertThat(cleanUpAmount("")).isEqualTo("");
        assertThat(cleanUpAmount(" ")).isEqualTo("");
        assertThat(cleanUpAmount("    €    ")).isEqualTo("");
        assertThat(cleanUpAmount("   11.356,324 €    ")).isEqualTo("11.356,324");
    }
}
