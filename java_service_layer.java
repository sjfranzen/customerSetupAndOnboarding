// JobExecutionService.java
package com.outputjob.tracker.service;

import com.outputjob.tracker.entity.*;
import com.outputjob.tracker.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class JobExecutionService {
    
    @Autowired
    private JobRepository jobRepository;
    
    @Autowired
    private JobExecutionRepository jobExecutionRepository;
    
    @Autowired
    private StatusHistoryRepository statusHistoryRepository;
    
    /**
     * Generate job executions for a specific date based on job frequency
     */
    @Transactional
    public List<JobExecution> generateExecutionsForDate(LocalDate date) {
        List<Job> activeJobs = jobRepository.findByActiveTrue();
        List<JobExecution> executions = new ArrayList<>();
        
        for (Job job : activeJobs) {
            if (shouldGenerateExecution(job, date)) {
                JobExecution execution = jobExecutionRepository
                    .findByJobIdAndExecutionDate(job.getId(), date)
                    .orElseGet(() -> createNewExecution(job, date));
                executions.add(execution);
            }
        }
        
        return executions;
    }
    
    /**
     * Determine if a job should be executed on a given date
     */
    private boolean shouldGenerateExecution(Job job, LocalDate date) {
        switch (job.getFileFrequency()) {
            case DAILY:
                return true;
            case WEEKLY:
                if (job.getExpectedDayOfWeek() != null) {
                    DayOfWeek dayOfWeek = DayOfWeek.valueOf(job.getExpectedDayOfWeek().toUpperCase());
                    return date.getDayOfWeek() == dayOfWeek;
                }
                return false;
            case MONTHLY:
                return date.getDayOfMonth() == 1; // First day of month
            case ON_DEMAND:
                return false; // Only created manually
            default:
                return false;
        }
    }
    
    /**
     * Create a new job execution
     */
    private JobExecution createNewExecution(Job job, LocalDate date) {
        JobExecution execution = new JobExecution();
        execution.setJob(job);
        execution.setExecutionDate(date);
        execution.setExpectedFilename(generateExpectedFilename(job, date));
        execution.setStatus(JobStatus.PENDING);
        return jobExecutionRepository.save(execution);
    }
    
    /**
     * Generate expected filename based on pattern
     */
    private String generateExpectedFilename(Job job, LocalDate date) {
        if (job.getFileNamePattern() != null) {
            return job.getFileNamePattern()
                .replace("{date}", date.toString())
                .replace("{customer}", job.getCustomer().getCode())
                .replace("{job}", job.getJobCode());
        }
        return String.format("%s_%s_%s.pdf", 
            job.getCustomer().getCode(), 
            job.getJobCode(), 
            date.toString());
    }
    
    /**
     * Update job execution status with history tracking
     */
    @Transactional
    public JobExecution updateStatus(Long executionId, JobStatus newStatus, String stage, String notes) {
        JobExecution execution = jobExecutionRepository.findById(executionId)
            .orElseThrow(() -> new RuntimeException("Job execution not found"));
        
        // Record status history
        StatusHistory history = new StatusHistory();
        history.setJobExecution(execution);
        history.setFromStatus(execution.getStatus() != null ? execution.getStatus().name() : null);
        history.setToStatus(newStatus.name());
        history.setStage(stage);
        history.setNotes(notes);
        history.setChangedBy("system"); // Replace with authenticated user
        statusHistoryRepository.save(history);
        
        // Update execution
        execution.setStatus(newStatus);
        if (stage != null) {
            execution.setCurrentStage(stage);
        }
        
        return jobExecutionRepository.save(execution);
    }
    
    /**
     * Mark file as received
     */
    @Transactional
    public JobExecution markFileReceived(Long executionId, String filename) {
        JobExecution execution = jobExecutionRepository.findById(executionId)
            .orElseThrow(() -> new RuntimeException("Job execution not found"));
        
        execution.setActualFilename(filename);
        execution.setFileReceivedAt(LocalDateTime.now());
        
        return updateStatus(executionId, JobStatus.RECEIVED, "File Ingestion", "File received: " + filename);
    }
    
    /**
     * Get dashboard summary for a date
     */
    public DashboardSummary getDashboardSummary(LocalDate date) {
        List<JobExecution> executions = jobExecutionRepository.findByExecutionDateOrderByStatus(date);
        
        DashboardSummary summary = new DashboardSummary();
        summary.setDate(date);
        summary.setTotalJobs(executions.size());
        
        for (JobExecution execution : executions) {
            switch (execution.getStatus()) {
                case PENDING:
                    summary.setPendingCount(summary.getPendingCount() + 1);
                    break;
                case RECEIVED:
                case PROCESSING:
                case PRINTED:
                case SHIPPED:
                    summary.setInProgressCount(summary.getInProgressCount() + 1);
                    break;
                case COMPLETED:
                    summary.setCompletedCount(summary.getCompletedCount() + 1);
                    break;
                case ERROR:
                case CANCELLED:
                    summary.setErrorCount(summary.getErrorCount() + 1);
                    break;
            }
        }
        
        summary.setExecutions(executions);
        return summary;
    }
}

// DashboardSummary.java DTO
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