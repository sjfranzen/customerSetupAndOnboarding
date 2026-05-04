package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.JobStatus;
import lombok.Data;
import java.time.LocalDate;
import java.util.Map;

@Data
public class WeeklyReport {
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalJobs;
    private int completedJobs;
    private int errorJobs;
    private double avgProcessingTime;
    private double onTimeRate;
    private Map<String, Long> customerBreakdown;
    private Map<JobStatus, Long> statusBreakdown;
}
