package de.aikiit.bilanzanalyser.upload;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public final class BatchUploadResult {
    private final int totalWorksheets;
    private final int processedWorksheets;
    private final int totalRows;
    private final int totalErrors;
    private final String errorMessage;

    public BatchUploadResult(int totalWorksheets, int processedWorksheets, int totalRows, int totalErrors, String errorMessage) {
        this.totalWorksheets = totalWorksheets;
        this.processedWorksheets = processedWorksheets;
        this.totalRows = totalRows;
        this.totalErrors = totalErrors;
        this.errorMessage = errorMessage;
    }

    public static BatchUploadResult success(int totalWorksheets, int totalRows, int totalErrors) {
        return new BatchUploadResult(totalWorksheets, totalWorksheets, totalRows, totalErrors, null);
    }

    public static BatchUploadResult partial(int totalWorksheets, int processedWorksheets, int totalRows, int totalErrors, String errorMessage) {
        return new BatchUploadResult(totalWorksheets, processedWorksheets, totalRows, totalErrors, errorMessage);
    }

    public static BatchUploadResult error(String errorMessage) {
        return new BatchUploadResult(0, 0, 0, 0, errorMessage);
    }

    public boolean isSuccessful() {
        return errorMessage == null || errorMessage.isEmpty();
    }
}
