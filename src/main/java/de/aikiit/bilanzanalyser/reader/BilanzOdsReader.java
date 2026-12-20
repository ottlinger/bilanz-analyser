package de.aikiit.bilanzanalyser.reader;

import de.aikiit.bilanzanalyser.entity.BilanzRow;
import lombok.Data;
import lombok.extern.log4j.Log4j2;
import org.odftoolkit.odfdom.doc.OdfSpreadsheetDocument;
import org.odftoolkit.odfdom.doc.table.OdfTable;
import org.odftoolkit.odfdom.doc.table.OdfTableCell;
import org.odftoolkit.odfdom.doc.table.OdfTableRow;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static de.aikiit.bilanzanalyser.reader.BilanzRowParser.fromOdfTableRow;

@Data
@Log4j2
public final class BilanzOdsReader {

    /**
     * How many "empty"-interpreted lines need to pass before we stop the processing.
     */
    public static final int DEFAULT_MAX_EMPTY_LINES = 25;

    private String tableName;
    private Path source;
    private int maxEmptyLines;

    public BilanzOdsReader(final String tableName, final Path source) {
        this(tableName, source, DEFAULT_MAX_EMPTY_LINES);
    }

    public BilanzOdsReader(final String tableName, final Path source, final int maxEmptyLines) {
        this.tableName = tableName;
        this.source = source;
        this.maxEmptyLines = Math.max(1, maxEmptyLines);
    }

    /**
     * Parses the given tableName in the configured ODS file.
     *
     * @return result object.
     * @throws IOException in case of general I/O errors as parsing errors are transformed into skipped rows.
     */
    public BilanzRowParserResult extractData() throws IOException {
        try {
            BilanzRowParserResult result = BilanzRowParserResult.empty();

            OdfTable table = readTable();
            if (table == null) {
                return result;
            }

            // ODS default is 1048576 albeit it's only empty rows
            log.debug("Given table '{}' has {} rows", this.tableName, table.getRowCount());

            List<BilanzRow> rows = new ArrayList<>();
            AtomicInteger counter = new AtomicInteger(0);
            AtomicInteger readRows = new AtomicInteger(0);
            AtomicInteger rowsWithParsingErrors = new AtomicInteger(0);

            for (int rowCount = 0; rowCount < table.getRowCount(); rowCount++) {
                OdfTableRow row = table.getRowByIndex(rowCount);

                if (counter.get() >= this.maxEmptyLines) {
                    log.info("STOPPING due to too many empty lines ({}) after having read {} non-empty rows in '{}'.", this.maxEmptyLines, readRows.get(), this.tableName);
                    break;
                }

                OdfTableCell cell = row.getCellByIndex(0);
                if (cell.getStringValue().isEmpty()) {
                    counter.incrementAndGet();
                    // skip empty rows
                } else {
                    counter.set(0);
                    readRows.incrementAndGet();
                    result = result.withRow();

                    Optional<BilanzRow> br = fromOdfTableRow(row, this.tableName);
                    if (br.isPresent()) {
                        rows.add(br.get());
                    } else {
                        rowsWithParsingErrors.incrementAndGet();
                        result = result.withError();
                    }
                }
            }

            log.info("Extracted {} rows from {} successfully, while skipping {} not well formatted rows.", rows.size(), this.tableName, rowsWithParsingErrors.get());
            return result.withRows(rows);
        } catch (Exception e) {
            throw new IOException(e);
        }
    }

    private OdfTable readTable() throws Exception {
        try (OdfSpreadsheetDocument document = OdfSpreadsheetDocument.loadDocument(source.toFile())) {
            return document.getTableByName(this.tableName);
        }
    }
}
