package de.aikiit.bilanzanalyser.upload;

import de.aikiit.bilanzanalyser.entity.Worksheet;
import lombok.extern.log4j.Log4j2;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Loads the bundled example spreadsheet into the in-memory database at startup.
 * Only active when {@code bilanz.sample-data.enabled=true} (e.g. via the {@code dev} profile).
 * <p>
 * Uses {@link CommandLineRunner} as a {@link org.springframework.core.Ordered} bean
 * to ensure it runs synchronously after {@code DataInitializer} but before the app is ready.
 */
@Component
@Order(1)
@Log4j2
@ConditionalOnProperty(name = "bilanz.sample-data.enabled", havingValue = "true")
public class SampleDataLoader implements CommandLineRunner {

    private static final String SAMPLE_FILE = "sample-data/example.ods";
    private static final String SAMPLE_SPENDING = Worksheet.AUSGABEN.getSheetName();
    private static final String SAMPLE_INCOME = Worksheet.EINNAHMEN.getSheetName();

    private final UploadAnalysisService uploadAnalysisService;

    public SampleDataLoader(final UploadAnalysisService uploadAnalysisService) {
        this.uploadAnalysisService = uploadAnalysisService;
    }

    @Override
    public void run(String @NonNull ... args) {
        try {
            Path tempFile = Files.createTempFile("bilanz-sample-spending", ".ods");
            try (InputStream in = new ClassPathResource(SAMPLE_FILE).getInputStream()) {
                Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);

                var result = uploadAnalysisService.processFile(SAMPLE_SPENDING, tempFile);
                uploadAnalysisService.flushDataIntoDatabase(result);
                log.info("Loading {} spending sample rows from {}", result.rowCount(), SAMPLE_FILE);

                var resultIncome = uploadAnalysisService.processFile(SAMPLE_INCOME, tempFile);
                uploadAnalysisService.flushDataIntoDatabase(resultIncome);
                log.info("Loading {} income sample rows from {}", resultIncome.rowCount(), SAMPLE_FILE);

                log.info("Sample data loading in DEV-mode finished successfully.");
            } finally {
                Files.deleteIfExists(tempFile);
            }
        } catch (IOException e) {
            log.error("Failed to load sample data", e);
        }
    }

}
