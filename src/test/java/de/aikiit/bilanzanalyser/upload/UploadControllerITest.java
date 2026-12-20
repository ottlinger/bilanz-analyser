package de.aikiit.bilanzanalyser.upload;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(UploadController.class)
class UploadControllerITest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UploadAnalysisService uploadAnalysisService;

    @MockitoBean
    private SourceService sourceService;

    @MockitoBean
    private UploadProgressService progressService;

    @Autowired
    private UploadController uploadController;

    @BeforeEach
    void setUp() {
        when(sourceService.getSources()).thenReturn(List.of("Ausgaben", "Einnahmen"));
        ReflectionTestUtils.setField(uploadController, "tempDir", System.getProperty("java.io.tmpdir"));
    }

    @Test
    void testGetUploadPage() throws Exception {
        mockMvc.perform(get("/upload"))
                .andExpect(status().isOk())
                .andExpect(view().name("upload"))
                .andExpect(model().attribute("worksheets", List.of("Ausgaben", "Einnahmen")))
                .andExpect(model().attribute("maxEmptyLines", 25));
    }

    @Test
    void testHandleFileUpload_emptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.ods", "application/vnd.oasis.opendocument.spreadsheet", new byte[0]);

        mockMvc.perform(multipart("/upload").file(file).param("maxEmptyLines", "25"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        verifyNoInteractions(uploadAnalysisService);
    }

    @Test
    void testHandleFileUpload_invalidContentType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "dummy content".getBytes());

        mockMvc.perform(multipart("/upload").file(file).param("maxEmptyLines", "25"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        verifyNoInteractions(uploadAnalysisService);
    }

    @Test
    void testHandleFileUpload_noWorksheets() throws Exception {
        when(sourceService.getSources()).thenReturn(List.of());

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.ods", "application/vnd.oasis.opendocument.spreadsheet", "dummy content".getBytes());

        mockMvc.perform(multipart("/upload").file(file).param("maxEmptyLines", "25"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());

        verifyNoInteractions(uploadAnalysisService);
    }

    @Test
    void testHandleFileUpload_success() throws Exception {
        List<String> worksheets = List.of("Ausgaben", "Einnahmen");
        UploadProgress progress = new UploadProgress("job-abc", worksheets);
        when(progressService.createJob(worksheets)).thenReturn(progress);
        when(uploadAnalysisService.processMultipleWorksheets(eq(worksheets), any(Path.class), eq(25), eq(progress)))
                .thenReturn(BatchUploadResult.success(2, 10, 0));

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.ods", "application/vnd.oasis.opendocument.spreadsheet", "dummy content".getBytes());

        mockMvc.perform(multipart("/upload").file(file).param("maxEmptyLines", "25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobId").value("job-abc"))
                .andExpect(jsonPath("$.worksheets[0]").value("Ausgaben"))
                .andExpect(jsonPath("$.worksheets[1]").value("Einnahmen"));

        verify(uploadAnalysisService, timeout(2000))
                .processMultipleWorksheets(eq(worksheets), any(Path.class), eq(25), eq(progress));
    }

    @Test
    void testGetUploadProgress_foundAndNotFound() throws Exception {
        UploadProgress progress = new UploadProgress("job-abc", List.of("Ausgaben", "Einnahmen"));
        progress.startWorksheet("Ausgaben", 0);
        progress.completeWorksheet("Ausgaben", 10, 9, 1);
        progress.startWorksheet("Einnahmen", 1);

        when(progressService.getJob("job-abc")).thenReturn(Optional.of(progress));
        when(progressService.getJob("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/upload/progress/job-abc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.jobId").value("job-abc"))
                .andExpect(jsonPath("$.currentWorksheet").value("Einnahmen"))
                .andExpect(jsonPath("$.currentIndex").value(2))
                .andExpect(jsonPath("$.totalWorksheets").value(2))
                .andExpect(jsonPath("$.progress").value(50))
                .andExpect(jsonPath("$.worksheets[0].status").value("COMPLETED"))
                .andExpect(jsonPath("$.worksheets[1].status").value("PROCESSING"));

        mockMvc.perform(get("/upload/progress/missing"))
                .andExpect(status().isNotFound());
    }
}
