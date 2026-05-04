package com.outputjob.tracker.service;

import lombok.Data;
import java.time.LocalDate;

@Data
public class DailySummary {
    private LocalDate date;
    private int totalJobs;
    private int completedJobs;
    private int inProgressJobs;
    private int pendingJobs;
    private int errorJobs;
    private int lateFiles;
    private int failedJobs;
    private double onTimeRate;
    private double avgProcessingTime;
}
