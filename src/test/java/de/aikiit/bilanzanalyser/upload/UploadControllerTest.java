package de.aikiit.bilanzanalyser.upload;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.servlet.ModelAndView;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UploadControllerTest {

    @Mock
    private UploadAnalysisService uploadAnalysisService;
    @Mock
    private SourceService sourceService;
    @Mock
    private UploadProgressService progressService;

    @InjectMocks
    private UploadController uploadController;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(uploadController, "tempDir", System.getProperty("java.io.tmpdir"));
    }

    @Test
    void testUploadPage() {
        when(sourceService.getSources()).thenReturn(List.of("Ausgaben", "Einnahmen"));

        ModelAndView mav = uploadController.upload();

        assertThat(mav.getViewName()).isEqualTo("upload");
        assertThat(mav.getModel().get("worksheets")).isEqualTo(List.of("Ausgaben", "Einnahmen"));
        assertThat(mav.getModel().get("maxEmptyLines")).isEqualTo(25);
    }

    @Test
    void testHandleFileUpload_emptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.ods",
                "application/vnd.oasis.opendocument.spreadsheet",
                new byte[0]
        );

        ResponseEntity<Map<String, Object>> response = uploadController.handleFileUpload(file, 10);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsKey("error");
        assertThat(response.getBody().get("error").toString()).contains("Datei");
        verifyNoInteractions(uploadAnalysisService);
    }

    @Test
    void testHandleFileUpload_invalidContentType() {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "dummy content".getBytes()
        );

        ResponseEntity<Map<String, Object>> response = uploadController.handleFileUpload(file, 10);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsKey("error");
        assertThat(response.getBody().get("error").toString()).contains("ODS");
        verifyNoInteractions(uploadAnalysisService);
    }

    @Test
    void testHandleFileUpload_noWorksheets() {
        when(sourceService.getSources()).thenReturn(List.of());

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.ods",
                "application/vnd.oasis.opendocument.spreadsheet",
                "dummy content".getBytes()
        );

        ResponseEntity<Map<String, Object>> response = uploadController.handleFileUpload(file, 10);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsKey("error");
        assertThat(response.getBody().get("error").toString()).contains("Arbeitsblätter");
        verifyNoInteractions(uploadAnalysisService);
    }

    @Test
    void testHandleFileUpload_success() {
        List<String> worksheets = List.of("Ausgaben", "Einnahmen");
        UploadProgress progress = new UploadProgress("job-123", worksheets);
        when(sourceService.getSources()).thenReturn(worksheets);
        when(progressService.createJob(worksheets)).thenReturn(progress);
        when(uploadAnalysisService.processMultipleWorksheets(eq(worksheets), any(Path.class), eq(10), eq(progress)))
                .thenReturn(BatchUploadResult.success(2, 42, 0));

        MockMultipartFile file = new MockMultipartFile(
                "file",
                "test.ods",
                "application/vnd.oasis.opendocument.spreadsheet",
                "dummy content".getBytes()
        );

        ResponseEntity<Map<String, Object>> response = uploadController.handleFileUpload(file, 10);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("jobId", "job-123");
        assertThat(response.getBody()).containsEntry("worksheets", worksheets);

        verify(uploadAnalysisService, timeout(2000))
                .processMultipleWorksheets(eq(worksheets), any(Path.class), eq(10), eq(progress));
    }

    @Test
    void testGetUploadProgress_found() {
        UploadProgress progress = new UploadProgress("job-123", List.of("Ausgaben", "Einnahmen"));
        progress.startWorksheet("Ausgaben", 0);
        when(progressService.getJob("job-123")).thenReturn(Optional.of(progress));

        ResponseEntity<Map<String, Object>> response = uploadController.getUploadProgress("job-123");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody())
                .containsEntry("jobId", "job-123")
                .containsEntry("uploading", true)
                .containsEntry("currentWorksheet", "Ausgaben")
                .containsEntry("currentIndex", 1)
                .containsEntry("totalWorksheets", 2)
                .containsEntry("progress", 0)
                .containsEntry("completed", false);
    }

    @Test
    void testGetUploadProgress_notFound() {
        when(progressService.getJob("unknown")).thenReturn(Optional.empty());

        ResponseEntity<Map<String, Object>> response = uploadController.getUploadProgress("unknown");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}
