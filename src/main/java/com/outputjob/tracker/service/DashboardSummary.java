package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.JobExecution;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class DashboardSummary {
    private LocalDate date;
    private int totalJobs;
    private int pendingCount;
    private int inProgressCount;
    private int completedCount;
    private int errorCount;
    private List<JobExecution> executions;
}
