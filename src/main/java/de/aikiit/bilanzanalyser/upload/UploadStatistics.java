package de.aikiit.bilanzanalyser.upload;

import lombok.Getter;

@Getter
public final class UploadStatistics {
    private final int savedCount;
    private final int errorCount;

    public UploadStatistics(int savedCount, int errorCount) {
        this.savedCount = savedCount;
        this.errorCount = errorCount;
    }
}
