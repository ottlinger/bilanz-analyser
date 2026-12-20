package de.aikiit.bilanzanalyser.upload;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class UploadProgress {

    public enum WorksheetStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        ERROR
    }

    public static final class WorksheetProgress {
        private final String name;
        private WorksheetStatus status = WorksheetStatus.PENDING;
        private int rows;
        private int savedEntries;
        private int errors;
        private String errorMessage = "";

        public WorksheetProgress(final String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        public WorksheetStatus getStatus() {
            return status;
        }

        public int getRows() {
            return rows;
        }

        public int getSavedEntries() {
            return savedEntries;
        }

        public int getErrors() {
            return errors;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }

    private final String jobId;
    private final List<WorksheetProgress> worksheets = new ArrayList<>();
    private final Map<String, WorksheetProgress> worksheetByName = new LinkedHashMap<>();
    private boolean uploading = true;
    private boolean completed = false;
    private int currentWorksheetIndex = 0;
    private String currentWorksheet = "";
    private String message = "Vorbereitung...";
    private String errorMessage = "";

    public UploadProgress(final String jobId, final List<String> worksheetNames) {
        this.jobId = jobId;
        for (String name : worksheetNames) {
            WorksheetProgress wp = new WorksheetProgress(name);
            this.worksheets.add(wp);
            this.worksheetByName.put(name, wp);
        }
    }

    public synchronized void startWorksheet(final String worksheetName, final int index) {
        this.currentWorksheet = worksheetName;
        this.currentWorksheetIndex = index + 1;
        this.message = "Verarbeite Arbeitsblatt: " + worksheetName;
        WorksheetProgress wp = worksheetByName.get(worksheetName);
        if (wp != null) {
            wp.status = WorksheetStatus.PROCESSING;
        }
    }

    public synchronized void completeWorksheet(final String worksheetName, final int rows, final int savedEntries, final int errors) {
        WorksheetProgress wp = worksheetByName.get(worksheetName);
        if (wp != null) {
            wp.status = WorksheetStatus.COMPLETED;
            wp.rows = rows;
            wp.savedEntries = savedEntries;
            wp.errors = errors;
        }
    }

    public synchronized void failWorksheet(final String worksheetName, final String error) {
        WorksheetProgress wp = worksheetByName.get(worksheetName);
        if (wp != null) {
            wp.status = WorksheetStatus.ERROR;
            wp.errorMessage = error != null ? error : "Unbekannter Fehler";
        }
    }

    public synchronized void finish() {
        this.uploading = false;
        this.completed = true;
        this.currentWorksheet = "";
        this.message = String.format("Abgeschlossen: %d Arbeitsblätter verarbeitet (%d Zeilen, %d Fehler).",
                worksheets.size(), getTotalRows(), getTotalErrors());
    }

    public synchronized void fail(final String error) {
        this.uploading = false;
        this.completed = false;
        this.errorMessage = error != null ? error : "Unbekannter Fehler";
        this.message = this.errorMessage;
    }

    public synchronized String getJobId() {
        return jobId;
    }

    public synchronized boolean isUploading() {
        return uploading;
    }

    public synchronized boolean isCompleted() {
        return completed;
    }

    public synchronized int getCurrentWorksheetIndex() {
        return currentWorksheetIndex;
    }

    public synchronized int getTotalWorksheets() {
        return worksheets.size();
    }

    public synchronized String getCurrentWorksheet() {
        return currentWorksheet;
    }

    public synchronized String getMessage() {
        return message;
    }

    public synchronized String getErrorMessage() {
        return errorMessage;
    }

    public synchronized int getTotalRows() {
        return worksheets.stream().mapToInt(WorksheetProgress::getRows).sum();
    }

    public synchronized int getTotalSavedEntries() {
        return worksheets.stream().mapToInt(WorksheetProgress::getSavedEntries).sum();
    }

    public synchronized int getTotalErrors() {
        return worksheets.stream().mapToInt(WorksheetProgress::getErrors).sum();
    }

    public synchronized int getProgress() {
        if (worksheets.isEmpty()) {
            return 0;
        }
        if (completed) {
            return 100;
        }
        long doneCount = worksheets.stream()
                .filter(w -> w.status == WorksheetStatus.COMPLETED || w.status == WorksheetStatus.ERROR)
                .count();
        return (int) ((doneCount * 100) / worksheets.size());
    }

    public synchronized Map<String, Object> toResponseMap() {
        List<Map<String, Object>> worksheetList = new ArrayList<>();
        for (WorksheetProgress wp : worksheets) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", wp.name);
            item.put("status", wp.status.name());
            item.put("rows", wp.rows);
            item.put("savedEntries", wp.savedEntries);
            item.put("errors", wp.errors);
            item.put("errorMessage", wp.errorMessage);
            worksheetList.add(item);
        }

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("jobId", jobId);
        map.put("uploading", uploading);
        map.put("completed", completed);
        map.put("currentWorksheet", currentWorksheet);
        map.put("currentIndex", currentWorksheetIndex);
        map.put("totalWorksheets", worksheets.size());
        map.put("progress", getProgress());
        map.put("message", message);
        map.put("errorMessage", errorMessage);
        map.put("processedRows", getTotalRows());
        map.put("savedEntries", getTotalSavedEntries());
        map.put("totalErrors", getTotalErrors());
        map.put("worksheets", worksheetList);
        return map;
    }
}
