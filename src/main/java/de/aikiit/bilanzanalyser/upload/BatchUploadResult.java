package de.aikiit.bilanzanalyser.upload;

public record BatchUploadResult(int totalWorksheets, int processedWorksheets, int totalRows, int totalErrors,
                                String errorMessage) {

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
