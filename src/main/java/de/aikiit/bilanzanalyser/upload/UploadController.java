package de.aikiit.bilanzanalyser.upload;

import de.aikiit.bilanzanalyser.reader.BilanzOdsReader;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

@Log4j2
@RestController
public final class UploadController {
    private static final String UPLOAD_DIR = "uploads-bilanz-analyser";

    private final UploadAnalysisService uploadAnalysisService;
    private final SourceService sourceService;
    private final UploadProgressService progressService;

    @Value("${java.io.tmpdir}")
    private String tempDir;

    public UploadController(final UploadAnalysisService uploadAnalysisService,
                            final SourceService sourceService,
                            final UploadProgressService progressService) {
        this.uploadAnalysisService = uploadAnalysisService;
        this.sourceService = sourceService;
        this.progressService = progressService;
    }

    @GetMapping("/upload")
    public ModelAndView upload() {
        ModelAndView mav = new ModelAndView("upload");
        mav.addObject("worksheets", sourceService.getSources());
        mav.addObject("maxEmptyLines", BilanzOdsReader.DEFAULT_MAX_EMPTY_LINES);
        return mav;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> handleFileUpload(
            @RequestParam("file") final MultipartFile file,
            @RequestParam(value = "maxEmptyLines", defaultValue = "25") final int maxEmptyLines) {

        int effectiveMaxEmptyLines = Math.max(1, maxEmptyLines);

        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Bitte wählen Sie eine Datei aus."));
        }

        if (!"application/vnd.oasis.opendocument.spreadsheet".equals(file.getContentType())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Nur ODS-Tabellenkalkulationsdateien erlaubt."));
        }

        List<String> worksheets = sourceService.getSources();
        if (worksheets.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Keine Arbeitsblätter konfiguriert."));
        }

        try {
            Path uploadDir = Paths.get(tempDir + File.separatorChar + UPLOAD_DIR);
            Files.createDirectories(uploadDir);

            Path destination = Paths.get(uploadDir.toString(), System.currentTimeMillis() + ".ods");
            file.transferTo(destination);

            UploadProgress progress = progressService.createJob(worksheets);

            Thread worker = new Thread(() -> {
                try {
                    BatchUploadResult result = uploadAnalysisService.processMultipleWorksheets(
                            worksheets, destination, effectiveMaxEmptyLines, progress);

                    if (result != null && !result.isSuccessful()) {
                        log.error("Batch upload failed: {}", result.getErrorMessage());
                    }
                } catch (Exception e) {
                    log.error("Unexpected error during batch upload", e);
                    progress.fail("Unerwarteter Fehler: " + e.getMessage());
                } finally {
                    try {
                        Files.deleteIfExists(destination);
                    } catch (IOException e) {
                        log.warn("Could not delete temporary file", e);
                    }
                }
            }, "ods-upload-" + progress.getJobId());
            worker.setDaemon(true);
            worker.start();

            return ResponseEntity.ok(Map.of(
                    "jobId", progress.getJobId(),
                    "worksheets", worksheets
            ));
        } catch (IOException e) {
            log.error(e.getMessage(), e);
            return ResponseEntity.internalServerError().body(Map.of("error", "Upload fehlgeschlagen: " + e.getMessage()));
        }
    }

    @GetMapping("/upload/progress/{jobId}")
    public ResponseEntity<Map<String, Object>> getUploadProgress(@PathVariable("jobId") final String jobId) {
        return progressService.getJob(jobId)
                .map(progress -> ResponseEntity.ok(progress.toResponseMap()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
