package de.aikiit.bilanzanalyser.upload;

import lombok.extern.log4j.Log4j2;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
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
 * Uses {@link ApplicationReadyEvent} so that it runs after all {@code CommandLineRunner}s
 * (e.g. {@code DataInitializer}) have completed and the base data exists.
 */
@Component
@Log4j2
@ConditionalOnProperty(name = "bilanz.sample-data.enabled", havingValue = "true")
public class SampleDataLoader {

    private static final String SAMPLE_FILE = "sample-data/example-ausgaben.ods";
    private static final String SAMPLE_SHEET = "Ausgaben";

    private final UploadAnalysisService uploadAnalysisService;

    public SampleDataLoader(final UploadAnalysisService uploadAnalysisService) {
        this.uploadAnalysisService = uploadAnalysisService;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadSampleData() throws IOException {
        Path tempFile = Files.createTempFile("bilanz-sample-", ".ods");
        try (InputStream in = new ClassPathResource(SAMPLE_FILE).getInputStream()) {
            Files.copy(in, tempFile, StandardCopyOption.REPLACE_EXISTING);
            var result = uploadAnalysisService.processFile(SAMPLE_SHEET, tempFile);
            uploadAnalysisService.flushDataIntoDatabase(result);
            log.info("Loading {} sample rows from {}", result.rowCount(), SAMPLE_FILE);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
