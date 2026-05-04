package com.outputjob.tracker.controller;

import com.outputjob.tracker.dto.FileReceivedRequest;
import com.outputjob.tracker.dto.StatusUpdateRequest;
import com.outputjob.tracker.entity.JobExecution;
import com.outputjob.tracker.entity.JobStatus;
import com.outputjob.tracker.repository.JobExecutionRepository;
import com.outputjob.tracker.service.JobExecutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/job-executions")
@CrossOrigin(origins = "*")
public class JobExecutionController {

    @Autowired
    private JobExecutionRepository jobExecutionRepository;

    @Autowired
    private JobExecutionService jobExecutionService;

    @GetMapping
    public List<JobExecution> getAllJobExecutions() {
        return jobExecutionRepository.findAll();
    }

    @GetMapping("/date/{date}")
    public List<JobExecution> getJobExecutionsByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return jobExecutionRepository.findByExecutionDate(date);
    }

    @GetMapping("/today")
    public List<JobExecution> getTodayJobExecutions() {
        return jobExecutionRepository.findByExecutionDate(LocalDate.now());
    }

    @GetMapping("/status/{status}")
    public List<JobExecution> getJobExecutionsByStatus(@PathVariable JobStatus status) {
        return jobExecutionRepository.findByStatus(status);
    }

    @PostMapping("/{id}/file-received")
    public ResponseEntity<JobExecution> markFileReceived(
            @PathVariable Long id,
            @RequestBody FileReceivedRequest request) {
        return jobExecutionRepository.findById(id)
            .map(execution -> {
                execution.setActualFilename(request.getFilename());
                execution.setFileReceivedAt(LocalDateTime.now());
                execution.setStatus(JobStatus.RECEIVED);
                return ResponseEntity.ok(jobExecutionRepository.save(execution));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/update-status")
    public ResponseEntity<JobExecution> updateStatus(
            @PathVariable Long id,
            @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(
            jobExecutionService.updateStatus(id, request.getStatus(), request.getStage(), request.getNotes())
        );
    }

    @PostMapping("/generate-today")
    public ResponseEntity<List<JobExecution>> generateTodayExecutions() {
        return ResponseEntity.ok(jobExecutionService.generateExecutionsForDate(LocalDate.now()));
    }
}
