// ReportingController.java
package com.outputjob.tracker.controller;

import com.outputjob.tracker.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportingController {
    
    @Autowired
    private ReportingService reportingService;
    
    /**
     * Get daily summary report
     * GET /api/reports/daily?date=2025-01-15
     */
    @GetMapping("/daily")
    public ResponseEntity<DailySummary> getDailySummary(
            @RequestParam(required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        DailySummary summary = reportingService.generateDailySummary(date);
        return ResponseEntity.ok(summary);
    }
    
    /**
     * Get weekly report
     * GET /api/reports/weekly?startDate=2025-01-01&endDate=2025-01-07
     */
    @GetMapping("/weekly")
    public ResponseEntity<WeeklyReport> getWeeklyReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        WeeklyReport report = reportingService.generateWeeklyReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }
    
    /**
     * Get current week report (convenience endpoint)
     * GET /api/reports/weekly/current
     */
    @GetMapping("/weekly/current")
    public ResponseEntity<WeeklyReport> getCurrentWeekReport() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(7);
        WeeklyReport report = reportingService.generateWeeklyReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }
    
    /**
     * Get customer performance report
     * GET /api/reports/customer/123?startDate=2025-01-01&endDate=2025-01-31
     */
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<CustomerPerformanceReport> getCustomerReport(
            @PathVariable Long customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        CustomerPerformanceReport report = reportingService.generateCustomerReport(
            customerId, startDate, endDate
        );
        return ResponseEntity.ok(report);
    }
    
    /**
     * Get SLA compliance report
     * GET /api/reports/sla?startDate=2025-01-01&endDate=2025-01-31
     */
    @GetMapping("/sla")
    public ResponseEntity<SLAComplianceReport> getSLAReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        SLAComplianceReport report = reportingService.generateSLAReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }
    
    /**
     * Get monthly SLA report (convenience endpoint)
     * GET /api/reports/sla/monthly?year=2025&month=1
     */
    @GetMapping("/sla/monthly")
    public ResponseEntity<SLAComplianceReport> getMonthlySLAReport(
            @RequestParam int year,
            @RequestParam int month) {
        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(startDate.lengthOfMonth());
        SLAComplianceReport report = reportingService.generateSLAReport(startDate, endDate);
        return ResponseEntity.ok(report);
    }
}

// Enhanced JobExecutionService with email notifications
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
public class JobExecutionServiceWithNotifications {
    
    @Autowired
    private JobRepository jobRepository;
    
    @Autowired
    private JobExecutionRepository jobExecutionRepository;
    
    @Autowired
    private StatusHistoryRepository statusHistoryRepository;
    
    @Autowired
    private EmailService emailService;
    
    /**
     * Update job execution status with email notifications
     */
    @Transactional
    public JobExecution updateStatusWithNotification(
            Long executionId, 
            JobStatus newStatus, 
            String stage, 
            String notes) {
        
        JobExecution execution = jobExecutionRepository.findById(executionId)
            .orElseThrow(() -> new RuntimeException("Job execution not found"));
        
        JobStatus oldStatus = execution.getStatus();
        
        // Record status history
        StatusHistory history = new StatusHistory();
        history.setJobExecution(execution);
        history.setFromStatus(oldStatus != null ? oldStatus.name() : null);
        history.setToStatus(newStatus.name());
        history.setStage(stage);
        history.setNotes(notes);
        history.setChangedBy("system");
        statusHistoryRepository.save(history);
        
        // Update execution
        execution.setStatus(newStatus);
        if (stage != null) {
            execution.setCurrentStage(stage);
        }
        
        JobExecution savedExecution = jobExecutionRepository.save(execution);
        
        // Send appropriate email notification
        try {
            switch (newStatus) {
                case RECEIVED:
                    emailService.sendFileReceivedNotification(savedExecution);
                    break;
                case COMPLETED:
                    emailService.sendJobCompletedNotification(savedExecution);
                    break;
                case ERROR:
                case CANCELLED:
                    emailService.sendErrorNotification(savedExecution, notes);
                    break;
                default:
                    // Send general status change notification
                    emailService.sendStatusChangeNotification(
                        savedExecution, 
                        oldStatus != null ? oldStatus.name() : "NONE", 
                        newStatus.name()
                    );
            }
        } catch (Exception e) {
            // Log error but don't fail the transaction
            System.err.println("Failed to send email notification: " + e.getMessage());
        }
        
        return savedExecution;
    }
    
    /**
     * Mark file as received with notification
     */
    @Transactional
    public JobExecution markFileReceivedWithNotification(Long executionId, String filename) {
        JobExecution execution = jobExecutionRepository.findById(executionId)
            .orElseThrow(() -> new RuntimeException("Job execution not found"));
        
        execution.setActualFilename(filename);
        execution.setFileReceivedAt(LocalDateTime.now());
        execution.setStatus(JobStatus.RECEIVED);
        
        JobExecution savedExecution = jobExecutionRepository.save(execution);
        
        // Send notification
        try {
            emailService.sendFileReceivedNotification(savedExecution);
        } catch (Exception e) {
            System.err.println("Failed to send email notification: " + e.getMessage());
        }
        
        return savedExecution;
    }
}