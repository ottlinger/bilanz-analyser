package de.aikiit.bilanzanalyser.upload;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class UploadProgressService {

    private final Map<String, UploadProgress> jobs = new ConcurrentHashMap<>();

    public UploadProgress createJob(final List<String> worksheets) {
        if (jobs.size() > 100) {
            jobs.entrySet().removeIf(entry -> !entry.getValue().isUploading());
        }
        String jobId = UUID.randomUUID().toString();
        UploadProgress progress = new UploadProgress(jobId, worksheets);
        jobs.put(jobId, progress);
        return progress;
    }

    public Optional<UploadProgress> getJob(final String jobId) {
        return Optional.ofNullable(jobs.get(jobId));
    }
}
